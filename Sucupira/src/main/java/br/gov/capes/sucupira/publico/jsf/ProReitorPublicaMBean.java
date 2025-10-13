package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.EnderecoURLDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.EnderecoURL;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;


/**
 * Responsável pelas consultas públicas de Pró-Reitores
 * 
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class ProReitorPublicaMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica{

	private static final String LISTA = "/public/consultas/coleta/proReitor/listaProReitor";;
	
	/** Representa a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Indica o identificador da Instituição de Ensino utilizado na consulta */
	private long idIesConsulta;
	
	/** Representa o nome do Pró-Reitor */
	private String nomeProReitor;
	
	/** Indica o nome do Pró-Reitor utilizado na consulta */
	private String nomeProReitorConsulta;
	
	/** Filtros utilizados na consulta */
	private boolean checkIes;
	private boolean checkProReitor;
	
	/** Representa uma lista de Pró-Reitores */
	private List<HashMap<String, Object>> proReitores;
	
	/** Indica a pessoa física visualizada */
	private PessoaFisica pessoaVisualizado;
	
	/** Representa o correio eletrônico do pro-reitor */
	private CorreioEletronico correioEletronicoIes;
	
	/** Indica a instituição de ensino visualizada */
	private InstituicaoEnsino instituicaoEnsinoVisualizado;
	
	/** Representa uma coleção de telefones associados a Instituição de Ensino */
	private Collection<Telefone> telefonesInstituicao;
	
	/** Representa o endereço físico do Pró-Reitor */
	private EnderecoFisico enderecoFisico;
	
	/** Representa uma coleção de endereços eletrônicos */
	private Collection<EnderecoURL> urlsInstituicao;
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		reset();
		return LISTA;
	}

	@Override
	public void reset() {
		instituicaoEnsino = new InstituicaoEnsino();
		nomeProReitor = "";
		proReitores = new ArrayList<HashMap<String, Object>>();
		checkIes = false;
		checkProReitor = false;
		idIesConsulta = 0;
		nomeProReitorConsulta = "";
		pessoaVisualizado = new PessoaFisica();
		instituicaoEnsinoVisualizado = new InstituicaoEnsino();
		correioEletronicoIes = new CorreioEletronico();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
	}
	
	@Override
	public boolean validate() {
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkIes)
			ValidatorUtil.validateRequired(instituicaoEnsino.getNmPessoa(), "Instituição de Ensino", lista);
		
		if (checkProReitor)
			ValidatorUtil.validateRequired(nomeProReitor, "Pró-Reitor", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	@Override
	public String consultar() throws Exception {
		
		if (!validate())
			return null;
		
		idIesConsulta = 0;
		nomeProReitorConsulta = "";
		
		if (checkIes)
			idIesConsulta = instituicaoEnsino.getId();
		
		if (checkProReitor)
			nomeProReitorConsulta = nomeProReitor;
		
		proReitores = getDao(ProReitorDao.class).consultaPUBLICO(idIesConsulta, nomeProReitorConsulta, getPaginacao());
		
		if(proReitores.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTA;
	}

	@Override
	public String visualizar() throws Exception {
		
		Long idPessoa = getParameterLong("id_proreitor");
		Long idInstituicao = getParameterLong("id_instituicao");
		
		pessoaVisualizado = new PessoaFisica();
		pessoaVisualizado.setId(idPessoa);
		pessoaVisualizado = getDao(ProReitorDao.class).findByPrimaryKey(pessoaVisualizado);
		
		instituicaoEnsinoVisualizado = new InstituicaoEnsino();
		instituicaoEnsinoVisualizado.setId(idInstituicao);
		instituicaoEnsinoVisualizado = getDao(InstituicaoEnsinoDao.class).findByPrimaryKey(instituicaoEnsinoVisualizado);		
		
		if(!ValidatorUtil.isEmpty(idInstituicao)){
			List<EnderecoFisico> ends = (List<EnderecoFisico>) getDao(EnderecoFisicoDao.class).findEnderecoFisicoByPessoa(idInstituicao);

			enderecoFisico = !ValidatorUtil.isEmpty(ends)?ends.get(0):(new EnderecoFisico());
			telefonesInstituicao = getDao(TelefoneDao.class).findTelefonesByPessoa(idInstituicao);
			urlsInstituicao = getDao(EnderecoURLDao.class).findAllEnderecosByPessoa(idInstituicao);
			pessoaVisualizado.setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idInstituicao));
			correioEletronicoIes = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(idPessoa);
			
		}
		
		return null;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public String getNomeProReitor() {
		return nomeProReitor;
	}

	public void setNomeProReitor(String nomeProReitor) {
		this.nomeProReitor = nomeProReitor;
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

	public List<HashMap<String, Object>> getProReitores() {
		return proReitores;
	}

	public void setProReitores(List<HashMap<String, Object>> proReitores) {
		this.proReitores = proReitores;
	}

	public PessoaFisica getPessoaVisualizado() {
		return pessoaVisualizado;
	}

	public void setPessoaVisualizado(PessoaFisica pessoaVisualizado) {
		this.pessoaVisualizado = pessoaVisualizado;
	}

	public InstituicaoEnsino getInstituicaoEnsinoVisualizado() {
		return instituicaoEnsinoVisualizado;
	}

	public void setInstituicaoEnsinoVisualizado(
			InstituicaoEnsino instituicaoEnsinoVisualizado) {
		this.instituicaoEnsinoVisualizado = instituicaoEnsinoVisualizado;
	}

	public Collection<Telefone> getTelefonesInstituicao() {
		return telefonesInstituicao;
	}

	public void setTelefonesInstituicao(Collection<Telefone> telefonesInstituicao) {
		this.telefonesInstituicao = telefonesInstituicao;
	}

	public EnderecoFisico getEnderecoFisico() {
		return enderecoFisico;
	}

	public void setEnderecoFisico(EnderecoFisico enderecoFisico) {
		this.enderecoFisico = enderecoFisico;
	}

	public Collection<EnderecoURL> getUrlsInstituicao() {
		return urlsInstituicao;
	}

	public void setUrlsInstituicao(Collection<EnderecoURL> urlsInstituicao) {
		this.urlsInstituicao = urlsInstituicao;
	}

	public CorreioEletronico getCorreioEletronicoIes() {
		return correioEletronicoIes;
	}

	public void setCorreioEletronicoIes(CorreioEletronico correioEletronicoIes) {
		this.correioEletronicoIes = correioEletronicoIes;
	}
}
