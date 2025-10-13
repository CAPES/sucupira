package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.StringUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.email.MailBody;
import br.gov.capes.arq.email.ServiceEmail;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve Pró-Reitores
 * 
 * @author Daniel Cunha, Thiago Adelino, Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ProReitorMBean extends SucupiraMBean<ProReitor>{

	private static final String LISTAGEM = "/gestaoppg/proReitor/listaProReitor";
	
	private static final String VIEW_ENVIO_MENSAGEM = "/gestaoppg/proReitor/envioMensagem";
	
	/** Responsável pelo envio de email */
	@EJB
	private ServiceEmail serviceEmail;
	
	/** Responsável pelas consulta referentes ao pró-reitor */
	@Inject
	private ProReitorDao proReitorDao;
	
	/** Responsável pelas consultas referente ao endereço físico */
	@Inject
	private EnderecoFisicoDao daoEnderecoFisico;
	
	/** Responsável pelas consultas referente ao telefone */
	@Inject
	private TelefoneDao daoTelefone;
	
	/** Responsável pelas consultas referente ao endereço eletrônico */
	@Inject
	private EnderecoURLDao daoEnderecoURL;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é pelo pró-reito. */
	private boolean checkProReitor;
	
	/** Indica o nome da instituição de ensino utilizado na consulta */
	private String nomeInstituicao;
	
	/** Indica o nome do pró-reitor utilizado na consulta */
	private String nomeProReitor;
	
	/** Indica uma coleção de telefones da Instituição de Ensino */
	private Collection<Telefone> telefonesInstituicao;

	/** Atributos utilizados no envio do e-mail */
	private String cc;
	private String email;
	private String mensagem;
	private String titulo;
	private UploadedFile uploadedFile;
	private List<UploadedFile> files;
	
	/** Indica o endereço físico */
	private EnderecoFisico enderecoFisico;
	
	/** Indica o endereço eletrônico */
	private Collection<EnderecoURL> urlsInstituicao;
	
	/** Instituicao de Ensino utilizada para o autocomplete */
	private InstituicaoEnsino instituicaoEnsino;

	/** Objeto carregado ao visualizar */
	private PessoaFisica pessoaVisualizado;
	
	/** Informações da pessoa ligada a uma Instituição de Ensino */
	private Map<String, Object> informacoesInstituicaoPessoa;
	
	/** Coleção utilizada para exibir o resultado da consulta */
	private Collection<ProReitor> proReitores;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Indica a consulta a ser realizada em uma Instituição de Ensino */
	private String iesConsulta;
	
	/** Indic a consulta de pró reitores */
	private String proReitorConsulta;
	
	/** Indica se só será considerado IES com tenha programa ativo */
	private boolean considerarSomenteIesComProgramaAtivo;
	
	/**
	 * Construtor padrão
	 */
	public ProReitorMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new ProReitor();
		proReitores = new ArrayList<ProReitor>();
		informacoesInstituicaoPessoa = new HashMap<String, Object>();
		
		setEnderecoFisico(new EnderecoFisico());
		
		checkIes = false;
		checkProReitor = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		
		tipoExibicaoRelatorio = "html";
		
		nomeProReitor = "";
		nomeInstituicao = "";
		
		considerarSomenteIesComProgramaAtivo = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por redirecionar para a página de consulta de pró-reitores
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		reset();
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por realizar a consulta de pró-reitores
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		checkTransacao("gestaoppg.proReitor.gerenciar");
		
		if(!validateConsulta())
			return null;
		
		iesConsulta = null;
		proReitorConsulta = null;
		
		if(checkIes)
			iesConsulta = nomeInstituicao;
		
		if(checkProReitor)
			if(StringUtils.isNumeric(nomeProReitor.replaceAll("[.-]", ""))) {
				proReitorConsulta = nomeProReitor.replaceAll("[.-]", "");
			}else {
				proReitorConsulta = nomeProReitor;
			}
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(proReitores))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return LISTAGEM;
	}
	
	/**
	 * Valida os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(nomeInstituicao, "Instituição de Ensino", lista);
		
		if(checkProReitor)
			ValidatorUtil.validateRequiredFiltroBusca(nomeProReitor, "Pró-Reitor", lista);
		
		addMensagens(lista);

		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pela geração do relatório XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		
		List<Long> listaIds = new ArrayList<Long>();
		for(ProReitor pr : proReitores)
			listaIds.add(pr.getPessoa().getId());
		
		Map<Long, String> mapEmail = getDao(CorreioEletronicoDao.class).findByPessoa(listaIds);
		
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Sigla IES", "Instituição de Ensino", "Pró-Reitor", "E-Mail"});
		for(ProReitor pr : proReitores){
			linhas.add(new String[]{pr.getIesAtual().getSgInstituicaoEnsino(), pr.getIesAtual().getNmPessoa(), pr.getPessoa().getNmPessoa(), mapEmail.get(pr.getPessoa().getId())});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	/**
	 * Método que carrega os dados da listagem
	 */
	@Override
	public void carregarDadosListagem(){
		proReitores = proReitorDao.findGeral(	iesConsulta, 
												proReitorConsulta, 
												considerarSomenteIesComProgramaAtivo,
												tipoExibicaoRelatorio.equals("xls") ? null : getPaginacao());
	}
	
	/**
	 * Responsável por visualizar os dados do Pró-reitor
	 * 
	 * @throws Exception
	 */
	public void visualizarProReitor() throws Exception{
		Long idPessoa = getParameterLong("id_proreitor");
		Long idInstituicao = getParameterLong("id_instituicao");
		
		if(!ValidatorUtil.isEmpty(idPessoa)){
			pessoaVisualizado = new PessoaFisica();
			pessoaVisualizado = proReitorDao.findByPrimaryKey(PessoaFisica.class, idPessoa);
		}
		
		instituicaoEnsino = getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, idInstituicao);
		
		if(!ValidatorUtil.isEmpty(idInstituicao)){
			Map<Long, EnderecoFisico>  ends = daoEnderecoFisico.findPrincipalByPessoaProjetado(Arrays.asList(idInstituicao), TipoFinalidadeEndereco.CONTATO);
			/* Representa o endereço, telefones e urls da pessoa.*/
			enderecoFisico = !ValidatorUtil.isEmpty(ends)?ends.get(idInstituicao):(new EnderecoFisico());
			telefonesInstituicao = daoTelefone.findTelefonesTipoContatoEPrincipalByPessoa(idInstituicao,TipoFinalidadeEndereco.CONTATO);
			urlsInstituicao = daoEnderecoURL.findAllEnderecosURLTipoContatoEPrincipalByPessoa(idInstituicao, TipoFinalidadeEndereco.CONTATO);
			pessoaVisualizado.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idPessoa));
		}
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem dos pró-reitores
	 * 
	 * @return
	 */
	public String voltarListagem(){
		checkTransacao("gestaoppg.proReitor.gerenciar");
		return LISTAGEM;
	}
	
	/**
	 * Método que direciona para a tela de envio de mensagem ao pro reitor
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarEnvioMensagem() throws DAOException{
		checkTransacao("gestaoppg.proReitor.gerenciar");
		
		Long idPessoa = getParameterLong("id_proreitor");
		Long idInstituicao = getParameterLong("id_instituicao");
		if(!ValidatorUtil.isEmpty(idPessoa)){
			pessoaVisualizado = getGenericDao().findByPrimaryKey(PessoaFisica.class, idPessoa);
			pessoaVisualizado.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idPessoa));
		
			if (ValidatorUtil.isEmpty(pessoaVisualizado.getCorreioEletronico())) {
				addMensagemErro("O Pró-reitor selecionado não possui e-mail cadastrado.");
				return LISTAGEM;
			}
			email = pessoaVisualizado.getCorreioEletronico().getDsCorreioEletronico();
			mensagem = "";
			titulo = "";
			cc = "";
		}
		
		if(!ValidatorUtil.isEmpty(idInstituicao)){
			instituicaoEnsino = getGenericDao().findByPrimaryKey(InstituicaoEnsino.class, idInstituicao);
		}
		
		files = new ArrayList<UploadedFile>();
		
		return VIEW_ENVIO_MENSAGEM;
	}
	
	/**
	 * Método que remove um arquivo anexado
	 * 
	 * @return
	 */
	public String removerItem(){
		int index = getParameterInt("index");
		
		files.remove(index);
		
		return null;
	}

	/**
	 * Método que submete o arquivo para o mbean
	 * 
	 * @throws IOException
	 */
	public String submeterArquivo() throws Exception{
		
		if(uploadedFile != null){
			
			if(ValidatorUtil.isEmpty(files))
				files = new ArrayList<UploadedFile>();
			
			if(((getTotalTamanhoArquivos()/1024)+(uploadedFile.getSize()/1024)) >= 2048){
				addMensagemErro("O(s) arquivo(s) que está tentando anexar ultrapassa(ram) o limite de 2MB");
				return null;
			}
			files.add(uploadedFile);
			uploadedFile = null;
		}else{
			addMensagemErro("É necessário Adicionar um arquivo para upload.");
		}
		
		return null;
	}
	
	/**
	 * Método que realiza a validação dos campos para envio de e-mail
	 */
	private void validarCamposEmail(){
		if(ValidatorUtil.isEmpty(titulo))
			addMensagemErro("Título: Campo obrigatório não informado.");
		if(ValidatorUtil.isEmpty(mensagem))
			addMensagemErro("Corpo da Mensagem: Campo obrigatório não informado.");
		if(!ValidatorUtil.isEmpty(mensagem) && mensagem.replaceAll("\\n|\\r", "").length() > 4000)
			addMensagemErro("Corpo da Mensagem não pode ter mais que 4000 caracteres.");
	}
	
	/**
	 * Método que envia o e-mail
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String enviarEmail() throws Exception{
		
		validarCamposEmail();
		if(isExisteMensagens())
			return null;
		try{
			MailBody mailBody = new MailBody();
			mailBody.setEmail(email);
			mailBody.setAssunto(titulo);
			mailBody.setMensagem(mensagem);
			String emailUsuario = getUsuarioLogado().getEmail();
			mailBody.setCc(emailUsuario + ";" + cc );
			for(UploadedFile uf:files){
				mailBody.addAttachment(uf.getBytes(), uf.getName());
			}
			serviceEmail.send(mailBody);
			addMensagemInformacao("Mensagem enviada com sucesso. Uma cópia da mensagem foi enviada ao usuário logado.");
		} catch(Exception e) {
			addMensagemErro(e.getMessage());
			throw new Exception();
		}
		
		return LISTAGEM;
	}
	
	/**
	 * Método que retorna o tamanho total em bytes dos arquivos anexados
	 * 
	 * @return
	 */
	public Long getTotalTamanhoArquivos(){
		Long total = (long) 0;
		if(!ValidatorUtil.isEmpty(files)){
			for(UploadedFile uf: files){
				total += uf.getSize();
			}
			return total;
		}
		return (long) 0;
	}
	
	public Collection<ProReitor> getProReitores() {
		return proReitores;
	}

	public void setProReitores(Collection<ProReitor> proReitores) {
		this.proReitores = proReitores;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckProReitor() {
		return checkProReitor;
	}

	public void setCheckProReitor(boolean checkProReitor) {
		this.checkProReitor = checkProReitor;
	}

	public String getNomeProReitor() {
		return nomeProReitor;
	}

	public void setNomeProReitor(String nomeProReitor) {
		this.nomeProReitor = nomeProReitor;
	}

	public PessoaFisica getPessoaVisualizado() {
		return pessoaVisualizado;
	}

	public void setPessoaVisualizado(PessoaFisica pessoaVisualizado) {
		this.pessoaVisualizado = pessoaVisualizado;
	}

	public Map<String, Object> getInformacoesInstituicaoPessoa() {
		return informacoesInstituicaoPessoa;
	}

	public void setInformacoesInstituicaoPessoa(
			Map<String, Object> informacoesInstituicaoPessoa) {
		this.informacoesInstituicaoPessoa = informacoesInstituicaoPessoa;
	}

	public EnderecoFisico getEnderecoFisico() {
		return enderecoFisico;
	}

	public void setEnderecoFisico(EnderecoFisico enderecoFisico) {
		this.enderecoFisico = enderecoFisico;
	}

	public EnderecoFisicoDao getDaoEnderecoFisico() {
		return daoEnderecoFisico;
	}

	public void setDaoEnderecoFisico(EnderecoFisicoDao daoEnderecoFisico) {
		this.daoEnderecoFisico = daoEnderecoFisico;
	}

	public TelefoneDao getDaoTelefone() {
		return daoTelefone;
	}

	public void setDaoTelefone(TelefoneDao daoTelefone) {
		this.daoTelefone = daoTelefone;
	}

	public Collection<Telefone> getTelefonesInstituicao() {
		return telefonesInstituicao;
	}

	public void setTelefonesInstituicao(Collection<Telefone> telefonesInstituicao) {
		this.telefonesInstituicao = telefonesInstituicao;
	}

	public EnderecoURLDao getDaoEnderecoURL() {
		return daoEnderecoURL;
	}

	public void setDaoEnderecoURL(EnderecoURLDao daoEnderecoURL) {
		this.daoEnderecoURL = daoEnderecoURL;
	}

	public Collection<EnderecoURL> getUrlsInstituicao() {
		return urlsInstituicao;
	}

	public void setUrlsInstituicao(Collection<EnderecoURL> urlsInstituicao) {
		this.urlsInstituicao = urlsInstituicao;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getNomeInstituicao() {
		return nomeInstituicao;
	}

	public void setNomeInstituicao(String nomeInstituicao) {
		this.nomeInstituicao = nomeInstituicao;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public List<UploadedFile> getFiles() {
		return files;
	}

	public void setFiles(List<UploadedFile> files) {
		this.files = files;
	}

	public String getCc() {
		return cc;
	}

	public void setCc(String cc) {
		this.cc = cc;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isConsiderarSomenteIesComProgramaAtivo() {
		return considerarSomenteIesComProgramaAtivo;
	}

	public void setConsiderarSomenteIesComProgramaAtivo(boolean considerarSomenteIesComProgramaAtivo) {
		this.considerarSomenteIesComProgramaAtivo = considerarSomenteIesComProgramaAtivo;
	}
}
