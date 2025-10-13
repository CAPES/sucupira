package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.MunicipioDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Municipio;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorPromotor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterCoordenadorReceptor;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDetalhamento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.MinterDinterInstituicao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.validador.ProgramaMinterDinterValidador;

@SucupiraScoped
public class MinterDinterTurmaForaSedeMBean extends ColetaOnlineMBean<ProgramaMinterDinter> implements ComponenteFileUploadListener {

	private static final String TRANSACAO = "coletaOnline_minterDinterTFS_gerenciar";
	
	private static final String LISTAGEM = "/coleta_online/minterDinter/listaMinterDinter";
	
	private static final String VISUALIZACAO = "/coleta_online/minterDinter/viewMinterDinter";
	
	private static final String FORMULARIO = "/coleta_online/minterDinter/formMinterDinter";

	
	/** Realiza as validações das regras de negócios */
	@EJB
	private ProcessadorProgramaMinterDinter processador;
	
	/** Responsável por realizar as consultas de programas interistitucionais */
	@Inject
	private ProgramaMinterDinterDao dao;
	
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoa;
	
	@Inject
	private ProgramaMinterDinterValidador validador;
	
	/** Repsonsável pelas operações referente a arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;

    @Inject
    protected ServicoPessoa servicoPessoa;
	
	/** Indica se a consulta é pela Intituição Receptora */
	private boolean checkIesReceptora;
	
	/** Indica se a consulta é pelo tipo do projeto */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo período de vigência */
	private boolean checkPeriodo;
	
	private PessoaJuridica iesReceptora;
	
	private TipoMinterDinter tipo;
	
	private Date inicio;
	
	private Date fim;

	private boolean somenteVigente = false;

	private Integer ano = CalendarUtil.getAnoAtual();
	
	/** Indica os programas encontrados na consulta */
	private List<ProgramaMinterDinter> programas;
	
	/** Indica o arquivo anexado */
	private UploadedFile uploaded;
	
	private long idTipoConsulta;
	private long idIesReceptoraConsulta;
	private Date inicioConsulta;
	private Date fimConsulta;
	
	private MinterDinterInstituicao minterDinterInstituicao;
	
	private MinterDinterCoordenadorPromotor coordenadorPromotor;
	
	private MinterDinterCoordenadorReceptor coordenadorReceptor;
	
	private MinterDinterDetalhamento detalhamento;
	
	@PostConstruct
	public void init() throws NegocioException {
		reset();
		
		if (isExisteParametro("operacao")) {
			String operacao = getParameter("operacao");
			if (operacao.equalsIgnoreCase("alteracao") && isExisteParametro("id_programa_minter_dinter")) {
				preAlterarManutencao();
			} else if (operacao.equalsIgnoreCase("visualizacao") && isExisteParametro("id_programa_minter_dinter")) {
				visualizar();
			}
		}
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new ProgramaMinterDinter();
		
		minterDinterInstituicao = null;
		coordenadorPromotor = new MinterDinterCoordenadorPromotor();
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		detalhamento = new MinterDinterDetalhamento();
		uploaded = null;
		
		tipo = new TipoMinterDinter();
		iesReceptora = new PessoaJuridica();
		inicio = fim = null;
		somenteVigente = false;

		
		programas = new ArrayList<ProgramaMinterDinter>();
		
		checkTipo = false;
		checkIesReceptora = false;
		checkPeriodo = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
		
		componenteCadastroPessoa.init();
		componenteCadastroPessoa.setRenderizaEmail(true);
		componenteCadastroPessoa.setRenderizaAbreviatura(true);
		componenteCadastroPessoa.setRenderizalabelIdentificador(true);
		componenteCadastroPessoa.setRenderizalabelNumero(true);
	}
	
	/**
	 * Responsável por recuperar os dados do programa que será alterado
	 * 
	 * @return
	 * @throws NegocioException
	 */
	private void preAlterarManutencao() throws NegocioException {
		checkTransacao(TRANSACAO);
		
		iniciarOperacao();
		
		long idProgramaMinterDinter = getParameterLong("id_programa_minter_dinter");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idProgramaMinterDinter);
		obj = getGenericDao().findByPrimaryKey(ProgramaMinterDinter.class, idProgramaMinterDinter);

		
		carregaDadosProjeto(obj);
		
		coordenadorPromotor = CloneUtil.cloneCloneable(obj.getCoordenadorAtual());
		if (ValidatorUtil.isNotEmpty(coordenadorPromotor)) 
			carregarDadosCoordenadorPromotor(coordenadorPromotor);
		else
			coordenadorPromotor = new MinterDinterCoordenadorPromotor();
	}

	@Override
	public String preAlterar() throws Exception {
		return FORMULARIO + "?operacao=alteracao&id_programa_minter_dinter=" + getIdObj() + "&";
	}

	/**
	 * Responsável por visualizar os dados de um programa minter/dinter
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	
	private void visualizar() throws NegocioException{
		checkTransacao(TRANSACAO);
		
		long idPrograma = getParameterLong("id_programa_minter_dinter");
		getGenericDao().checkExitencia(ProgramaMinterDinter.class, idPrograma);
		
		objView = getGenericDao().findByPrimaryKey(ProgramaMinterDinter.class, idPrograma);
		
		carregaDadosProjeto(objView);
		if (ValidatorUtil.isNotEmpty(objView.getCoordenadorAtual())) 
			carregarDadosCoordenadorPromotor(objView.getCoordenadorAtual());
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
			Map<Long,IdentificadorRegistrado> identificadores = getDao(IdentificadorRegistradoDao.class).findIdentificadorByPessoaTipoDocumento(idsPessoa, 
					TipoIdentificadorRegistrado.CPF, TipoIdentificadorRegistrado.PASSAPORTE);
			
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
			throw new NegocioException("Ocorreu um erro ao carregar os documentos anexados ao Programa.", e.getCause());
		}
	}



	public String entrarModuloMinterDinterTurmaForaSede() {
	    ano = CalendarUtil.getAnoAtual();
	    somenteVigente = true;
	    return LISTAGEM;
    }

	
	/**
	 * Responsável por realizar a consulta dos programas minter/dinter
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		checkTransacao(TRANSACAO);
		
		idTipoConsulta = 0;
		idIesReceptoraConsulta = 0;
		inicioConsulta = null;
		fimConsulta = null;
        somenteVigente = false;
		
		ListaMensagens lista = new ListaMensagens();


        //TODO: Criar parâmetro - Comitando para gerar versão
		if( ValidatorUtil.isEmpty(ano) || ano < 2017 ) {
            lista.addErro("O Ano do Programa deve ser maior ou igual a 2017");
        }
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo do Programa", lista);
			idTipoConsulta = tipo.getId();
		}
		
		if(checkIesReceptora){
			ValidatorUtil.validateRequiredFiltroBusca(iesReceptora, "Instituição Receptora", lista);
			idIesReceptoraConsulta = iesReceptora.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(inicio, fim, "Período de Vigência", lista);
			ValidatorUtil.validaOrdemTemporalDatas(inicio, fim, true, "Período de Vigência", lista);
			inicioConsulta = inicio;
			fimConsulta = fim;
		}
		
		addMensagens(lista);
		
		if(!lista.isEmpty())
			return null;
		
		carregarDadosListagem();

		if(programas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}

	
	@Override
	public void carregarDadosListagem() {
		programas = dao.findGeral(somenteVigente,ano,idTipoConsulta, null, 0, 0, 0, idIesReceptoraConsulta, inicioConsulta, fimConsulta, getProgramaIesAtual().getId(), getPaginacao());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws IOException 
	 */
	private boolean validate() {	
		ListaMensagens lista = validador.validaDadosProjetoMinterDinter(obj);
		
		lista.addAll(validador.validaDadosCoordenadorPromotor(coordenadorPromotor));
		lista.addAll(validador.validaDadosDetalhamento(obj.getDetalhamento()));
		lista.addAll(validador.validaDadosInstituicaoReceptora(obj));
		lista.addAll(validador.validaDadosDocumentos(obj));
		
		if (ValidatorUtil.isNotEmpty(obj.getInicio()) && ValidatorUtil.isNotEmpty(obj.getDetalhamento().getFimPrevisto()))
			ValidatorUtil.validaOrdemTemporalDatas(obj.getInicio(), obj.getDetalhamento().getFimPrevisto(), true, "Data de Fim Previsto", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por alterar os dados de um programa minter/dinter.
	 * 
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws ArqException 
	 */
	public String alterar() throws ArqException {
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		obj.setCoordenadorAtual(coordenadorPromotor);
		processador.cadastrar(obj);
		
		finalizarOperacao();
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Registro de Programa");
		
		return redirect(LISTAGEM);
	}
	
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		
		try {

            componenteCadastroPessoa.atualizarValoresPessoa(e);

            if (ValidatorUtil.isNotEmpty(componenteCadastroPessoa.getPessoaFisica())) {
                componenteCadastroPessoa.setAbreviaturas(getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(componenteCadastroPessoa.getPessoaFisica().getId()));
                componenteCadastroPessoa.setDisableDados(true);
            } else {
            	
            	componenteCadastroPessoa.setDisableDados(false);

                //Se o identificador nao for vazio busca na receita
                if (!isEmpty(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
                    servicoPessoa.carregarPessoaFisica(componenteCadastroPessoa.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), componenteCadastroPessoa.getPessoaFisica(), getUsuarioLogado().getLogin());

                componenteCadastroPessoa.setAbreviaturas(new ArrayList<NomeAbnt>());

                if (componenteCadastroPessoa.getPessoaFisica().getPais() == null) {
                    componenteCadastroPessoa.getPessoaFisica().setPais(new Pais());
                }

                if (componenteCadastroPessoa.getIdentificadorRegistrado().getPaisExpedidor() == null) {
                    componenteCadastroPessoa.getIdentificadorRegistrado().setPaisExpedidor(new Pais());
                }
            }
        } catch (Exception e1) {
            // Caso não encontre o cpf, significa que a pessoa não existe
            addMensagemErro("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.");
        }
	}
	
	public void iniciaAlteracaoIesReceptora(ActionEvent e) {
		long idIesReceptora = getParameterLong("id_ies_receptora");
		
		for (MinterDinterInstituicao iesR : obj.getInstituicoes()) {
			if (iesR.getInstituicao().getId() == idIesReceptora) {
				minterDinterInstituicao = CloneUtil.clone(iesR);
				break;
			}
		}
		
		componenteCadastroPessoa.init();
		
		if (minterDinterInstituicao.getCoordenadorAtual() != null) {
			coordenadorReceptor = CloneUtil.cloneCloneable(minterDinterInstituicao.getCoordenadorAtual());
			
			componenteCadastroPessoa.setPessoaFisica(coordenadorReceptor.getCoordenador());
			
			componenteCadastroPessoa.setIdentificadorRegistrado(new IdentificadorRegistrado());
			componenteCadastroPessoa.getIdentificadorRegistrado().setTipoIdentificadorRegistrado(
					new TipoIdentificadorRegistrado(coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId()));
			componenteCadastroPessoa.getIdentificadorRegistrado().setNumeroIdentificadorRegistrado(
					coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			componenteCadastroPessoa.getIdentificadorRegistrado().setPaisExpedidor(
					new Pais(coordenadorReceptor.getCoordenador().getIdentificadorRegistrado().getPaisExpedidor().getId()));
			
			componenteCadastroPessoa.setCorreioEletronico(CloneUtil.clone(coordenadorReceptor.getCoordenador().getCorreioEletronico()));
			componenteCadastroPessoa.setAbreviaturas(coordenadorReceptor.getCoordenador().getNomesAbreviados());
			
			if (ValidatorUtil.isNotEmpty(coordenadorReceptor.getCoordenador()))
				componenteCadastroPessoa.setDisableDados(true);
		}
	}
	
	public void alteraIesReceptora(ActionEvent e) {
		
		coordenadorReceptor.setCoordenador(componenteCadastroPessoa.getPessoaFisica());
		coordenadorReceptor.getCoordenador().setIdentificadorRegistrado(componenteCadastroPessoa.getIdentificadorRegistrado());
		coordenadorReceptor.getCoordenador().setCorreioEletronico(componenteCadastroPessoa.getCorreioEletronico());
		coordenadorReceptor.getCoordenador().setNomesAbreviados(componenteCadastroPessoa.getAbreviaturas());
		
		ListaMensagens errosReceptora = validador.validaInstituicaoReceptora(minterDinterInstituicao, coordenadorReceptor);
		if (!errosReceptora.isEmpty()){
			addMensagens(errosReceptora);
			return;
		}
		
		boolean isIesNova = true;
		for (MinterDinterInstituicao iesR : obj.getInstituicoes()) {
			if (iesR.getInstituicao().getId() == minterDinterInstituicao.getInstituicao().getId()) {
				iesR.setCoordenadorAtual(CloneUtil.cloneCloneable(coordenadorReceptor));
				isIesNova = false;
				break;
			}
		}
		
		if (isIesNova) {
			minterDinterInstituicao.setCoordenadorAtual(coordenadorReceptor);
			obj.getInstituicoes().add(minterDinterInstituicao);
		}
		
		finalizaOperacaoIesReceptora(null);
	}
	
	public void finalizaOperacaoIesReceptora(ActionEvent e) {
		coordenadorReceptor = new MinterDinterCoordenadorReceptor();
		minterDinterInstituicao = null;
		componenteCadastroPessoa.init();
	}
	
	public void selecionarCoordenador(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		carregarDadosCoordenadorPromotor(coordenadorPromotor);
	}
	
	private void carregarDadosCoordenadorPromotor(MinterDinterCoordenadorPromotor coordenadorPromotor){
		coordenadorPromotor.setCoordenador((getDao(PessoaDao.class).findPessoaFisicabyId(coordenadorPromotor.getCoordenador().getId())));
		coordenadorPromotor.getCoordenador().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class)
				.findByPessoaTipoIdentificador(coordenadorPromotor.getCoordenador().getId(), TipoIdentificadorRegistrado.CPF));
		coordenadorPromotor.getCoordenador().setCorreioEletronico(new CorreioEletronico());
		coordenadorPromotor.getCoordenador().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class)
				.findEmailPrincipal(coordenadorPromotor.getCoordenador().getId()));
	}
	
	/**
	 * Realiza o download do arquivo anexado
	 * @return
	 * @throws Exception
	 */
	public void realizarDownloadDocumento(long idDocumento) throws Exception{
		if (idDocumento > 0)
			arquivoMBean.recuperaArquivo(idDocumento);		
	}
	
	@Override
	public void adicionaAnexo() {
		
		ListaMensagens lista = validador.validaInsercaoDocumento(uploaded, obj.getDocumentos());
		
		if (!lista.isEmpty()) {
			addMensagens(lista);
			return;
		}
		
		try {
			Arquivo arquivo = new Arquivo(uploaded);
			MinterDinterDocumento documento = new MinterDinterDocumento();
			documento.setArquivo(arquivo);
			obj.getDocumentos().add(documento);
			uploaded = null;
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void removeAnexo(EntidadeArquivo e) {
		for (int i=0; i < obj.getDocumentos().size(); i++) {
			if (obj.getDocumentos().get(i).getArquivo().getNome().equalsIgnoreCase(e.getArquivo().getNome())) {
				obj.getDocumentos().remove(i);
				addMensagemInformacao("Arquivo removido com sucesso!");
				return;
			}
		}
		addMensagemErro("Não foi possível remover o arquivo. Tente novamente.");
	}

	@Override
	public List<? extends EntidadeArquivo> getAnexos() {
		return obj.getDocumentos();
	}

	@Override
	public UploadedFile getUploadedFile() {
		return uploaded;
	}

	@Override
	public void setUploadedFile(UploadedFile uploaded) {
		this.uploaded = uploaded;
	}
	
	public void carregaDadosLocalPrevisto(AjaxBehaviorEvent e) {
		if (ValidatorUtil.isNotEmpty(obj.getDetalhamento().getMunicipio())) {
			obj.getDetalhamento().getMunicipio().setUf(getDao(UFDao.class).findByMunicipio(obj.getDetalhamento().getMunicipio().getId()));
		}
	}
	
	/**
	 * Recupera todos os tipos de programas interinstitucionais
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipos() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
	}
	
	/**
	 * Autocomplete com os docentes que podem ser coordenador do projeto Minter Dinter
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocentes(String cpfNome) throws Exception{
		return toSelectItens(getDao(DocenteDao.class).findAutoCompleteDocentePermanentePrograma(cpfNome, obj.getPrograma().getId()), 
				"relacionamentoPessoa.subPapel.pessoa.id", "relacionamentoPessoa.subPapel.pessoa.nomeCpf");
	}

	/**
	 * Responsável por polular o autocomplete de locais previstos da execução do projeto
	 * @param nome
	 * @return
	 */
	public List<SelectItem> locaisPrevistos(String nome) {
		return toSelectItens(getDao(MunicipioDao.class).findMunicipioUfNomeByNome(nome), "id", "descricaoEstado");
	}

	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoa() {
		return componenteCadastroPessoa;
	}

	public void setComponenteCadastroPessoa(ComponenteCadastroPessoaMBean componenteCadastroPessoa) {
		this.componenteCadastroPessoa = componenteCadastroPessoa;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public PessoaJuridica getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(PessoaJuridica iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public List<ProgramaMinterDinter> getProgramas() {
		return programas;
	}

	public void setProgramas(List<ProgramaMinterDinter> programas) {
		this.programas = programas;
	}

	public UploadedFile getUploaded() {
		return uploaded;
	}

	public void setUploaded(UploadedFile uploaded) {
		this.uploaded = uploaded;
	}

	public MinterDinterInstituicao getMinterDinterInstituicao() {
		return minterDinterInstituicao;
	}

	public void setMinterDinterInstituicao(MinterDinterInstituicao minterDinterInstituicao) {
		this.minterDinterInstituicao = minterDinterInstituicao;
	}

	public MinterDinterCoordenadorPromotor getCoordenadorPromotor() {
		return coordenadorPromotor;
	}

	public void setCoordenadorPromotor(MinterDinterCoordenadorPromotor coordenadorPromotor) {
		this.coordenadorPromotor = coordenadorPromotor;
	}

	public MinterDinterCoordenadorReceptor getCoordenadorReceptor() {
		return coordenadorReceptor;
	}

	public void setCoordenadorReceptor(MinterDinterCoordenadorReceptor coordenadorReceptor) {
		this.coordenadorReceptor = coordenadorReceptor;
	}

	public MinterDinterDetalhamento getDetalhamento() {
		return detalhamento;
	}

	public void setDetalhamento(MinterDinterDetalhamento detalhamento) {
		this.detalhamento = detalhamento;
	}

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }
}
