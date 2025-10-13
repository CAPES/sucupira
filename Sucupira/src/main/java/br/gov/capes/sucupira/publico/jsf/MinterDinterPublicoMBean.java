package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

/**
 * Responsável pela consulta pública de programas minter/dinter
 * 
 * @author Cristiano Gomes
 *
 */

@Named
@ViewScoped
public class MinterDinterPublicoMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica {

	private static final String LISTA = "/public/consultas/coleta/minterDinter/listaMinterDinter";
	
	/** Responsável por realizar as consultas públicas referente a proposta Minter/Dinter */
	@Inject
	private ProgramaMinterDinterDao dao;
	
	/** Filtros utilizados na consulta */
	private boolean checkTipo;
	private boolean checkPrograma;
	private boolean checkIesMantenedora;
	private boolean checkInstReceptora;
	private boolean checkPeriodo;
	
	/** Representa o programa Minter/Dinter */
	private ProgramaMinterDinter programaMinterDinter;
	
	private PessoaJuridica instReceptora;
	
	/** Representa o programa de pós-graduação da Instituição de Ensino mantenedora */
	private Programa programaIesMantenedora;
	
	/** Representa uma lista de programas intersinstitucionais */
	private List<ProgramaMinterDinter> programasMinterDinter;
	
	private long idTipo;
	private String nomePrograma = null;
	private long idPrograma;
	private long idIesMantenedora;
	private long idInstReceptora;
	private Date inicio = null;
	private Date fim = null;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Representa a visualização do programa interinstitucional */
	private ProgramaMinterDinter programaView;
	
	/**
	 * Construtor padrão
	 */
	public MinterDinterPublicoMBean() {
		reset();
	}
	
	@PostConstruct
	public void init() throws Exception {
		if (isExisteParametro("idPrograma")) {
			visualizar();
		}
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		return redirect(LISTA);
	}

	@Override
	public void reset() {
		programaMinterDinter = new ProgramaMinterDinter();
		instReceptora = new PessoaJuridica();
		
		programasMinterDinter = new ArrayList<ProgramaMinterDinter>();
		model = new ListDataModel<ProgramaMinterDinter>(programasMinterDinter);
		
		checkTipo = false;
		checkPrograma = false;
		checkIesMantenedora = false;
		checkInstReceptora = false;
		checkPeriodo = false;
		programaIesMantenedora = new Programa();
		
		programaView = new ProgramaMinterDinter();
		
		getPaginacao().setPaginaAtual(1);
		setPaginaListagem(LISTA);
	}

	@Override
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTipo)
			ValidatorUtil.validateRequiredFiltroBusca(programaMinterDinter.getTipoPrograma(), "Tipo do Programa", lista);
		
		if(checkIesMantenedora)
			ValidatorUtil.validateRequiredFiltroBusca(programaMinterDinter.getIesMantenedora(), "Instituição Promotora", lista);
		
		if(checkPrograma){
			if(checkIesMantenedora)
				ValidatorUtil.validateRequiredFiltroBusca(programaIesMantenedora.getId(), "Programa", lista);
			else
				ValidatorUtil.validateRequiredFiltroBusca(programaIesMantenedora.getNome(), "Programa", lista);
		}
		
		if(checkInstReceptora)
			ValidatorUtil.validateRequiredFiltroBusca(instReceptora, "Instituição Receptora", lista);
		
		if(checkPeriodo)
			ValidatorUtil.validaDatasNoPeriodoInformado(programaMinterDinter.getInicio(), programaMinterDinter.getFim(), "Período de Vigência", lista);
			ValidatorUtil.validaOrdemTemporalDatas(programaMinterDinter.getInicio(), programaMinterDinter.getFim(), true, "Período de Vigência", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	@Override
	public String consultar() throws Exception {
		if (!validate())
			return null;
		
		idTipo = 0;
		nomePrograma = null;
		idPrograma = 0;
		idIesMantenedora = 0;
		idInstReceptora = 0;
		inicio = null;
		fim = null;
		
		if(checkTipo)
			idTipo = programaMinterDinter.getTipoPrograma().getId();
		
		if(checkPrograma){
			if(checkIesMantenedora)
				idPrograma = programaIesMantenedora.getId();
			else
				nomePrograma = programaIesMantenedora.getNome();
		}
		
		if(checkIesMantenedora)
			idIesMantenedora = programaMinterDinter.getIesMantenedora().getId();
		
		if(checkInstReceptora)
			idInstReceptora = instReceptora.getId();
		
		if(checkPeriodo){
			inicio = programaMinterDinter.getInicio();
			fim = programaMinterDinter.getFim();
		}
		
		setPaginacao(new PaginacaoListagem(1));
		carregarDadosListagem();
		
		if(programasMinterDinter.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return LISTA;
	}

	/**
	 * Método responsável por carregar os dados de listagem
	 */
	public void carregarDadosListagem(){
		programasMinterDinter = dao.findGeralPUBLICO(idTipo, nomePrograma, idPrograma, idIesMantenedora, idInstReceptora, inicio, fim, getPaginacao());
		model = new ListDataModel<ProgramaMinterDinter>(programasMinterDinter);
	}
	
	@Override
	public String visualizar() throws Exception {
		long idPrograma = getParameterLong("idPrograma");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idPrograma);
		
		programaView = dao.findProgramaMinterDinterPUBLICO(idPrograma);
		
		programaView.setCoordenadoresPromotor(getGenericDao().findByField(MinterDinterCoordenadorPromotor.class, "minterDinter.id", programaView.getId()));
		programaView.setDocumentos(getGenericDao().findByField(MinterDinterDocumento.class, "minterDinter.id", programaView.getId()));
		programaView.setDetalhamento(getGenericDao().findByExactField(MinterDinterDetalhamento.class, "minterDinter.id", programaView.getId()));
		
		List<MinterDinterCoordenadorReceptor> coordRecep = getGenericDao().findByField(MinterDinterCoordenadorReceptor.class, 
				"minterDinterInstituicao.id", SucupiraUtil.getIdsObjetos(programaView.getInstituicoes()));
		if (ValidatorUtil.isNotEmpty(coordRecep)) {
			coordenadores : for (MinterDinterCoordenadorReceptor coordenador : coordRecep) {
				for (MinterDinterInstituicao iesR : programaView.getInstituicoes()) {
					if (iesR.equals(coordenador.getMinterDinterInstituicao())) {
						if (ValidatorUtil.isEmpty(iesR.getCoordenadoresReceptor()))
							iesR.setCoordenadoresReceptor(new ArrayList<MinterDinterCoordenadorReceptor>());
						
						iesR.getCoordenadoresReceptor().add(coordenador);
						continue coordenadores;
					}
				}
			}
		}
		
		programaView.getProgramaIes().getInstituicaoEnsino().setTelefones(getGenericDao().findByField(Telefone.class, "pessoa.id", programaView.getProgramaIes().getInstituicaoEnsino().getId()));
		for (MinterDinterInstituicao mdInst : programaView.getInstituicoes())
			mdInst.getInstituicao().setTelefones(getGenericDao().findByField(Telefone.class, "pessoa.id", programaView.getProgramaIes().getInstituicaoEnsino().getId()));
		
		carregaDadosProjeto(programaView);
		
		return null;
	}
	
	private void carregaDadosProjeto(ProgramaMinterDinter projeto) throws NegocioException {
		if (ValidatorUtil.isEmpty(projeto.getDetalhamento())) {
			projeto.setDetalhamento(new MinterDinterDetalhamento());
			projeto.getDetalhamento().setMinterDinter(projeto);
			projeto.getDetalhamento().setMunicipio(new Municipio());
		}
		
		Map<MinterDinterInstituicao, MinterDinterCoordenadorReceptor> mapaCoordReceptor = new HashMap<MinterDinterInstituicao, MinterDinterCoordenadorReceptor>();
		
		for (MinterDinterInstituicao iesR : projeto.getInstituicoes()) {
			if (ValidatorUtil.isNotEmpty(iesR.getCoordenadoresReceptor())) {
				for (MinterDinterCoordenadorReceptor coordR : iesR.getCoordenadoresReceptor()) {
					if (ValidatorUtil.isEmpty(coordR.getFim())) {
						
						coordR.getCoordenador().setCorreioEletronico(new CorreioEletronico());
						coordR.getCoordenador().setNomesAbreviados(new ArrayList<NomeAbnt>());
						coordR.getCoordenador().setIdentificadorRegistrado(new IdentificadorRegistrado());
						
						mapaCoordReceptor.put(iesR, coordR);
						iesR.setCoordenadorAtual(coordR);
						break;
						
					}
				}
			}
		}
		
		if (ValidatorUtil.isNotEmpty(mapaCoordReceptor)) {
			
			List<Long> idsPessoa = SucupiraUtil.getIdsObjetos(mapaCoordReceptor.values(), "coordenador.id");
			
			Map<Pessoa,CorreioEletronico> correios = getDao(CorreioEletronicoDao.class).findPrincipalByPessoa(idsPessoa);
			Map<Long,List<NomeAbnt>> abreviaturas = getDao(NomeAbntDao.class).findAbreviaturasByPessoas(idsPessoa);
			Map<Long,IdentificadorRegistrado> identificadores = getDao(IdentificadorRegistradoDao.class).findIdentificadorByPessoaTipoDocumento(idsPessoa, TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);
			
			for (MinterDinterInstituicao iesR : projeto.getInstituicoes()) {
				
				if (correios.containsKey(iesR.getCoordenadorAtual().getCoordenador()))
					iesR.getCoordenadorAtual().getCoordenador().setCorreioEletronico(correios.get(iesR.getCoordenadorAtual().getCoordenador()));
				
				if (abreviaturas.containsKey(iesR.getCoordenadorAtual().getCoordenador().getId())) {
					List<NomeAbnt> abreviaturaPrincipal = abreviaturas.get(iesR.getCoordenadorAtual().getCoordenador().getId());
					for (NomeAbnt abreviaturaP : abreviaturaPrincipal)
						abreviaturaP.setNomeAbntPrincipal(true);
					
					iesR.getCoordenadorAtual().getCoordenador().setNomesAbreviados(abreviaturaPrincipal);
				}
				
				if (identificadores.containsKey(iesR.getCoordenadorAtual().getCoordenador().getId()))
					iesR.getCoordenadorAtual().getCoordenador().setIdentificadorRegistrado(identificadores.get(iesR.getCoordenadorAtual().getCoordenador().getId()));
			}
		}
		
		if (ValidatorUtil.isNotEmpty(projeto.getCoordenadoresPromotor())) {
			for (MinterDinterCoordenadorPromotor coordP : projeto.getCoordenadoresPromotor()){
				if (ValidatorUtil.isEmpty(coordP.getFim())) {
					projeto.setCoordenadorAtual(coordP);
					break;
				}
			}
		}
		
		try {
			if (ValidatorUtil.isNotEmpty(projeto.getDocumentos())) {
				for (MinterDinterDocumento doc : projeto.getDocumentos()) {
					doc.setArquivo(arquivoMBean.getArquivo(doc.getIdDocumento()));
				}
			}
		} catch (ServicoDocumentosException e) {
			throw new NegocioException("Ocorreu um erro ao carregar os documentos anexados ao projeto.", e.getCause());
		}
	}
	
	/**
	 * Realiza o download do arquivo anexado
	 * @return
	 * @throws Exception
	 */
	public void realizarDownloadDocumento(long idDocumento) throws Exception{
		if (idDocumento > 0)
			arquivoMBean.recuperaArquivo(idDocumento);
		
		return;
	}
	
	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception{
		checkIesMantenedora = true;
		if(programaMinterDinter.getIesMantenedora() != null && programaMinterDinter.getIesMantenedora().getId() > 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(programaMinterDinter.getIesMantenedora().getId()), "id", "descricao");
	}
	
	@Override
	public String cancelar(){
		finalizarOperacao();
		return INDEX;
	}
	
	public Collection<SelectItem> getTipos() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}
	
	public List<SelectItem> pessoasJuridicasComProgramaAprovado(String nome){
		List<ProgramaMinterDinter> listaProgramaMinterDinter =  dao.findByNomePessoaJurdica(nome.trim());
		
		List<PessoaJuridica> listaPessoaJuridica = new ArrayList<PessoaJuridica>();
		for(ProgramaMinterDinter programaMinterDinter: listaProgramaMinterDinter) {
			
			PessoaJuridica pessoaJuridica = new PessoaJuridica();
			pessoaJuridica.setId(programaMinterDinter.getInstituicaoEnsino().getId());
			pessoaJuridica.setNmPessoa(programaMinterDinter.getInstituicaoEnsino().getNmPessoa());
			pessoaJuridica.setNmFantasiaPessoaJuridica(programaMinterDinter.getInstituicaoEnsino().getNmFantasiaPessoaJuridica());
			if(!listaPessoaJuridica.contains(pessoaJuridica)) {
				listaPessoaJuridica.add(pessoaJuridica);
			}
		}
		
		return toSelectItens(listaPessoaJuridica, "id", "descricao");
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckIesMantenedora() {
		return checkIesMantenedora;
	}

	public void setCheckIesMantenedora(boolean checkIesMantenedora) {
		this.checkIesMantenedora = checkIesMantenedora;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public ProgramaMinterDinter getProgramaMinterDinter() {
		return programaMinterDinter;
	}

	public void setProgramaMinterDinter(ProgramaMinterDinter programaMinterDinter) {
		this.programaMinterDinter = programaMinterDinter;
	}

	public List<ProgramaMinterDinter> getProgramasMinterDinter() {
		return programasMinterDinter;
	}

	public void setProgramasMinterDinter(List<ProgramaMinterDinter> programasMinterDinter) {
		this.programasMinterDinter = programasMinterDinter;
	}

	public ProgramaMinterDinter getProgramaView() {
		return programaView;
	}

	public void setProgramaView(ProgramaMinterDinter programaView) {
		this.programaView = programaView;
	}

	public Programa getProgramaIesMantenedora() {
		return programaIesMantenedora;
	}

	public void setProgramaIesMantenedora(Programa programaIesMantenedora) {
		this.programaIesMantenedora = programaIesMantenedora;
	}

	public boolean isCheckInstReceptora() {
		return checkInstReceptora;
	}

	public void setCheckInstReceptora(boolean checkInstReceptora) {
		this.checkInstReceptora = checkInstReceptora;
	}

	public PessoaJuridica getInstReceptora() {
		return instReceptora;
	}

	public void setInstReceptora(PessoaJuridica instReceptora) {
		this.instReceptora = instReceptora;
	}
}
