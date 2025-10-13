package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CoordenacaoAreaDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;

/**
 * Responsável pela consulta pública de Coordenadores de Área de Avaliação
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@ViewScoped
public class CoordenadorAreaAvaliacaoPublicoMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica {

	private static final String LISTA = "/public/consultas/coleta/coordenadorAreaAvaliacao/listaCoordenadorAreaAvaliacao";
	
	/** Responsável pelas consultas públicas de coordenador de área de avaliação */
		
	private boolean checkCoordenador;
	
	private boolean checkAreaAvaliacao;
	
	/** Indica o nome de coordenador */
	private String nomeCoordenador;
	
	/** Indica o nome da área de avaliação */
	private Long idAreaAvaliacao;
	
	/** Indica o nome do coordenador de área de avaliação para a consulta */
	private String nomeCoordenadorConsulta;
	
	/** Indica o nome da área de avaliação para a consulta */
	private AreaAvaliacao areaConsulta;
	
	/** Indica uma lista de coordenação de áreas de avaliação */
	private List<AreaAvaliacao> coordenacaoAreas;
	
	/** Indica a área de avaliação visualizada */
	private AreaAvaliacao areaAvaliacaoVisualizada;
	
	/** Indica a titulação do coordenador */
	private TituloPessoaFisica titulacaoCoordenador;
	
	/** Indica a titulação de coordenador adjunto */
	private TituloPessoaFisica titulacaoAdjunto;
	
	/** Indica a titulação de coordenador adjunto profissional */
	private TituloPessoaFisica titulacaoAdjuntoProfissional;
	
	/** Indica a coordenação de área */
	private CoordenacaoArea coordenacaoArea;
	
	/** Indica o coordenador relacionado a Instituição de Ensino */
	private InstituicaoEnsino iesCoordenador;
	
	/** Indica o coordenador adjunto relacionado a Instituição de Ensino */
	private InstituicaoEnsino iesAdjunto;
	
	/** Indica o coordenador profissional relacionado a Instituição de Ensino */
	private InstituicaoEnsino iesProfissonal;
	
	
	/**
	 * Construtor padrão
	 */
	public CoordenadorAreaAvaliacaoPublicoMBean(){
		reset();
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		
		return redirect(LISTA);
	}

	
	@Override
	public void reset() {
		checkCoordenador = false;
		checkAreaAvaliacao = false;
		
		areaConsulta = new AreaAvaliacao();
		
		nomeCoordenador = null;
		idAreaAvaliacao = null;
		
		coordenacaoAreas = new ArrayList<AreaAvaliacao>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}
	

	@Override
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkCoordenador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeCoordenador, "Coordenador de Área/Adjunto", lista);
		
		if (checkAreaAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areaConsulta, "Área de Avaliação", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	@Override
	public String consultar() throws Exception {
		if (!validate())
			return null;
		
		nomeCoordenadorConsulta = "";
		idAreaAvaliacao = null;
		setPaginacao(new PaginacaoListagem(1));
		
		if (checkCoordenador)
			nomeCoordenadorConsulta = nomeCoordenador.trim();
		
		if (checkAreaAvaliacao)
			idAreaAvaliacao = areaConsulta.getId();
			
		carregarDadosListagem();
		
		if(coordenacaoAreas.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTA;
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem(){
		
		coordenacaoAreas = getDao(CoordenacaoAreaDao.class).findAreaAvaliacaoByPessoaArea(nomeCoordenadorConsulta, 
				idAreaAvaliacao, null, getPaginacao());	
		
	}


	public String getNomeCoordenadorArea(AreaAvaliacao ca){
		
		String nome = ca.getCoordenador().getNmPessoa();
		
		String sgIes = "-";
		
		if (ca.getCoordenadorArea() != null)
			sgIes = ((InstituicaoEnsino) ca.getCoordenadorArea().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
		
		return nome+" ("+sgIes+")";
	}
	
	public String getNomeAdjunto(AreaAvaliacao ca){
		
		if (ValidatorUtil.isNotEmpty(ca.getAdjunto())){
			String nome = ca.getAdjunto().getNmPessoa();
			
			String sgIes = "-";
			if (ca.getCoordenadorAdjunto() != null)
				sgIes = ((InstituicaoEnsino) ca.getCoordenadorAdjunto().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
			
			return nome+" ("+sgIes+")";
		} else
			return "-";
	}

	public String getNomeAdjuntoProfissional(AreaAvaliacao ca){
	
		if (ValidatorUtil.isNotEmpty(ca.getAdjuntoProfissional())){
			String nome = ca.getAdjuntoProfissional().getNmPessoa();
			
			String sgIes = "-";
			if (ca.getCoordenadorAdjuntoProfissional() != null)
				sgIes = ((InstituicaoEnsino) ca.getCoordenadorAdjuntoProfissional().getRelacionamentoPessoa().getSuperPapel().getPessoa()).getSgInstituicaoEnsino();
			
			
			return nome+" ("+sgIes+")";
		} else
			return "-";
	}
	
	@Override
	public String visualizar() throws Exception {
		Long idAreaAvaliacao = getParameterLong("idArea");
		
		if (ValidatorUtil.isEmpty(coordenacaoAreas))
			carregarDadosListagem();
		
		for (AreaAvaliacao area : coordenacaoAreas){
			
			if (area.getId() == idAreaAvaliacao){
				areaAvaliacaoVisualizada = area;
				break;
			}
			
		}
		
		if(ValidatorUtil.isEmpty(areaAvaliacaoVisualizada))
			throw new ContentNotFoundException("Área de avaliação não encontrada");
		
		if(areaAvaliacaoVisualizada.getCoordenador() != null){
			areaAvaliacaoVisualizada.setCoordenador(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getCoordenador()));
			areaAvaliacaoVisualizada.getCoordenador().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()));
			areaAvaliacaoVisualizada.getCoordenador().setCorreioEletronico(getDao(CorreioEletronicoDao.class).
										findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()));
			titulacaoCoordenador = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getCoordenador().getId()) ;
		
		}
		if(areaAvaliacaoVisualizada.getAdjunto() != null){
			areaAvaliacaoVisualizada.setAdjunto(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getAdjunto()));
			areaAvaliacaoVisualizada.getAdjunto().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()));
			areaAvaliacaoVisualizada.getAdjunto().setCorreioEletronico(getDao(CorreioEletronicoDao.class).
										findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()));
			titulacaoAdjunto = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getAdjunto().getId()) ;		
		
		}
		if(areaAvaliacaoVisualizada.getAdjuntoProfissional() != null){
			areaAvaliacaoVisualizada.setAdjuntoProfissional(getGenericDao().findByPrimaryKey(areaAvaliacaoVisualizada.getAdjuntoProfissional()));
			areaAvaliacaoVisualizada.getAdjuntoProfissional().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()));
			areaAvaliacaoVisualizada.getAdjuntoProfissional().setCorreioEletronico(getDao(CorreioEletronicoDao.class).
					findCorreioEletronicoByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()));
			titulacaoAdjuntoProfissional = getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(areaAvaliacaoVisualizada.getAdjuntoProfissional().getId()) ;		
			
		}	
		
		return null;
	}
	
	public String getNomeCoordenador(CoordenacaoArea ca){
		
		InstituicaoEnsino ies = getDao(InstituicaoEnsinoDao.class).findIesByPessoa(ca.getAreaAvaliacao().getAdjunto().getId(), false, true, false);
		
		if(ies == null)
			ies = new InstituicaoEnsino();
		
		String nomeAdjunto = ca.getAreaAvaliacao().getAdjunto().getNmPessoa();
		
		if(ies.getSgInstituicaoEnsino() != null)
			nomeAdjunto += "(" + ies.getSgInstituicaoEnsino() + ")";
		
		ies = getDao(InstituicaoEnsinoDao.class).findIesByPessoa(ca.getAreaAvaliacao().getCoordenador().getId(), true, false, false);
		
		if(ies == null)
			ies = new InstituicaoEnsino();
		
		String nomeCoord = ca.getAreaAvaliacao().getCoordenador().getNmPessoa();
		String nomeIes = ies.getNmPessoa();
		
		if(ies.getSgInstituicaoEnsino() != null){
			nomeCoord += "(" + ies.getSgInstituicaoEnsino() + ")";
			nomeIes += "(" + ies.getSgInstituicaoEnsino() + ")";
		}
		
		ca.getRelacionamentoPessoa().getSuperPapel().getPessoa().setNmPessoa(nomeIes);
		ca.getAreaAvaliacao().getAdjunto().setNmPessoa(nomeAdjunto);
		
		return nomeCoord;
	}
	
	public boolean isCheckCoordenador() {
		return checkCoordenador;
	}

	public void setCheckCoordenador(boolean checkCoordenador) {
		this.checkCoordenador = checkCoordenador;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public String getNomeCoordenador() {
		return nomeCoordenador;
	}

	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}

	public Long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(Long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getNomeCoordenadorConsulta() {
		return nomeCoordenadorConsulta;
	}

	public void setNomeCoordenadorConsulta(String nomeCoordenadorConsulta) {
		this.nomeCoordenadorConsulta = nomeCoordenadorConsulta;
	}

	public AreaAvaliacao getAreaConsulta() {
		return areaConsulta;
	}

	public void setAreaConsulta(AreaAvaliacao areaConsulta) {
		this.areaConsulta = areaConsulta;
	}

	public List<AreaAvaliacao> getCoordenacaoAreas() {
		return coordenacaoAreas;
	}

	public void setCoordenacaoAreas(List<AreaAvaliacao> coordenacaoAreas) {
		this.coordenacaoAreas = coordenacaoAreas;
	}

	public AreaAvaliacao getAreaAvaliacaoVisualizada() {
		return areaAvaliacaoVisualizada;
	}

	public void setAreaAvaliacaoVisualizada(AreaAvaliacao areaAvaliacaoVisualizada) {
		this.areaAvaliacaoVisualizada = areaAvaliacaoVisualizada;
	}

	public TituloPessoaFisica getTitulacaoCoordenador() {
		return titulacaoCoordenador;
	}

	public void setTitulacaoCoordenador(TituloPessoaFisica titulacaoCoordenador) {
		this.titulacaoCoordenador = titulacaoCoordenador;
	}

	public TituloPessoaFisica getTitulacaoAdjunto() {
		return titulacaoAdjunto;
	}

	public void setTitulacaoAdjunto(TituloPessoaFisica titulacaoAdjunto) {
		this.titulacaoAdjunto = titulacaoAdjunto;
	}

	public CoordenacaoArea getCoordenacaoArea() {
		return coordenacaoArea;
	}

	public void setCoordenacaoArea(CoordenacaoArea coordenacaoArea) {
		this.coordenacaoArea = coordenacaoArea;
	}

	public TituloPessoaFisica getTitulacaoAdjuntoProfissional() {
		return titulacaoAdjuntoProfissional;
	}

	public void setTitulacaoAdjuntoProfissional(
			TituloPessoaFisica titulacaoAdjuntoProfissional) {
		this.titulacaoAdjuntoProfissional = titulacaoAdjuntoProfissional;
	}

	public InstituicaoEnsino getIesCoordenador() {
		return iesCoordenador;
	}

	public void setIesCoordenador(InstituicaoEnsino iesCoordenador) {
		this.iesCoordenador = iesCoordenador;
	}

	public InstituicaoEnsino getIesAdjunto() {
		return iesAdjunto;
	}

	public void setIesAdjunto(InstituicaoEnsino iesAdjunto) {
		this.iesAdjunto = iesAdjunto;
	}

	public InstituicaoEnsino getIesProfissonal() {
		return iesProfissonal;
	}

	public void setIesProfissonal(InstituicaoEnsino iesProfissonal) {
		this.iesProfissonal = iesProfissonal;
	}
	
}
