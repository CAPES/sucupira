package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.EnderecoFisico;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.jsf.ColetaOnlineMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoTelefoneDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIesPeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorProgramaInstituicaoEnsino;

@Named
@ConversationScoped
public class ProgramaInstituicaoEnsinoMBean extends ColetaOnlineMBean<ProgramaInstituicaoEnsino>{

	private final String TRANSACAO_GERENCIAR_PROGRAMA = "gestaoppg.programas.gerenciar";
	private final String TRANSACAO_GERENCIAR_PROGRAMA_ONLINE = "coletaOnline.dadosCadastraisPrograma.gerenciar";
	
	@EJB
	private ProcessadorProgramaInstituicaoEnsino processador;
	
	/** Responsável pelo gerenciamento de pessoas */
	@Inject
	private ServicoPessoa servicoPessoa;

	@Inject
	DiscenteDao discenteDao;

	@Inject
	ParticipanteExternoDao participanteExternoDao;

	@Inject
	CoordenadorProgramaDao coordenadorProgramaDao;
	
	private ProgramaInstituicaoEnsinoTelefone programaInstituicaoEnsinoTelefone;
	
	private ProgramaIesPeriodo periodo;	
		
	@Inject
	private AutorizacaoHelper authHelper;	
		
	
	@PostConstruct
	public void init() {
		reset();
	}
	
	/**
	 * Limpa os dados do programa instituição de ensino para cadastro
	 */
	private void reset(){
		obj = new ProgramaInstituicaoEnsino();
		obj.setProgramaInstituicaoEnsinoTelefone(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
		obj.getEnderecoFisico().inicializaDados();
		periodo = new ProgramaIesPeriodo();
		resetFax();
		resetProgramaInstituicaoEnsinoTelefone();
	}
	
	private void resetFax() {
		obj.setFax(new ProgramaInstituicaoEnsinoTelefone());
		obj.getFax().init();
	}
	
	private void resetProgramaInstituicaoEnsinoTelefone() {
		programaInstituicaoEnsinoTelefone = new ProgramaInstituicaoEnsinoTelefone();
		programaInstituicaoEnsinoTelefone.setTelefone(new Telefone());
	}
	
	private void resetProgramaEnderecoFisico() {
		obj.setEnderecoFisico(new EnderecoFisico());
		obj.getEnderecoFisico().inicializaDados();
	}
	
	/**
	 * Carrega os dados para a visualização de um programa instituição de ensino
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idProgramaIes = getParameterLong("id_programa_instituicao_ensino");
		getGenericDao().checkExitencia(ProgramaInstituicaoEnsino.class, idProgramaIes);		
		iniciarOperacao();		
		objView = getGenericDao().findByPrimaryKey(ProgramaInstituicaoEnsino.class, idProgramaIes);				
		List<ProgramaInstituicaoEnsinoTelefone> listaProgramaTelefone = getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findGeralProjetado(objView.getId());
		for(ProgramaInstituicaoEnsinoTelefone pTel : listaProgramaTelefone){
			if(pTel.isFax()){
				objView.setFax(pTel);
				break;
			}
		}
	}
	
	/**
	 * Ponto de entrada para alterar um programa instituição
	 * @throws DAOException 
	 */
	public String preAlterar() throws DAOException {
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		reset();
		
		long idProgramaIes = getParameterLong("id_programa_instituicao_ensino");
		getGenericDao().checkExitencia(ProgramaInstituicaoEnsino.class, idProgramaIes);
		
		iniciarOperacao();
		
		obj = getGenericDao().findByPrimaryKey(ProgramaInstituicaoEnsino.class, idProgramaIes);
		
		obj.setPeriodos(getGenericDao().findByField(ProgramaIesPeriodo.class, "programaInstituicaoEnsino.id", idProgramaIes));

		obj.setDiscentes(discenteDao.findDiscenteByFilters(obj.getInstituicaoEnsino().getId(), obj.getPrograma().getId(), 0, 0, "", false, false, ' '));

		obj.setParticipantesExterno(participanteExternoDao.findParticipanteExeternoByIdProgramaIes(obj.getPrograma().getId(), idProgramaIes));

		obj.setDocentes(getDao(DocenteDao.class).findDocentesByPpgIes(obj.getPrograma().getId(), obj.getInstituicaoEnsino().getId()));
		
		obj.setCoordenadorPrograma(coordenadorProgramaDao.findCoordenadorProgramaVigenteByProgramaEIes(obj.getPrograma().getId(), idProgramaIes, obj.getInstituicaoEnsino().getId()));

		ordenarDatas(obj.getPeriodos());
		
		obj.setProgramaInstituicaoEnsinoTelefone(getDao(ProgramaInstituicaoEnsinoTelefoneDao.class).findGeralProjetado(obj.getId()));
		
		for(ProgramaInstituicaoEnsinoTelefone pTel : obj.getProgramaInstituicaoEnsinoTelefone()){
			if(pTel.isFax()){
				obj.setFax(pTel);
				obj.getProgramaInstituicaoEnsinoTelefone().remove(pTel);
				break;
			}
		}
		
		if(ValidatorUtil.isEmpty(obj.getFax())){
			resetFax();
		}
		
		if(ValidatorUtil.isEmpty(obj.getCorreioEletronico())){
			obj.setCorreioEletronico(new CorreioEletronico());
		}
		
		return null;
	}
	
	/**
	 * Ponto de entrada para se cadastrar um novo programa instituição de ensino
	 * @return
	 */
	public String preCadastrar(Programa programa){
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		iniciarOperacao();
		reset();
		obj.setPrograma(programa);
		
		return null;
	}
	
	/**
	 * Valida os dados preenchidos da instituição selecionada
	 * @return
	 * @throws NegocioException 
	 */
	private void validate() throws NegocioException{
		processador.validaDadosObrigatoriosProgramaInstituicaoEnsino(obj);
	}

	/**
	 * Cadastra um programa instituição de ensino
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public boolean cadastrar() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		validate();
		
		boolean alteracao = obj.getId() > 0;
		
		processador.cadastrar(obj);
		
		if(alteracao){
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Instituição de Ensino");
		}else{
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Instituição de Ensino");
		}
		
		finalizarOperacao();
		
		return true;
	}
	
	public void removerProgramaInstituicaoEnsino(long idProgramaIes) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR_PROGRAMA, TRANSACAO_GERENCIAR_PROGRAMA_ONLINE);
		
		ProgramaInstituicaoEnsino pies = getGenericDao().findByPrimaryKey(ProgramaInstituicaoEnsino.class, idProgramaIes);
		if(pies != null){
			processador.removerProgramaInstituicaoEnsino(pies);
		}
		
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Instituição de Ensino");
	}
	
	public void atualizarInstituicaoEnsinoPrincipal(List<ProgramaInstituicaoEnsino> programasInstituicaoEnsino,long idPrograma) throws DAOException {
		processador.atualizarInstituicaoEnsinoPrincipal(programasInstituicaoEnsino, idPrograma);	
	}
	
	/**
	 * Método responsável pela seleção de uma Instiuição de Ensino
	 * 
	 * @param event
	 * @throws Exception
	 */
	public void selecionarInstituicaoEnsino(AjaxBehaviorEvent event) throws Exception{
		if(ValidatorUtil.isNotEmpty(obj.getInstituicaoEnsino())){
			EnderecoFisico endereco = getDao(EnderecoFisicoDao.class).findEnderecoFisicoPrincipalByPessoa(obj.getInstituicaoEnsino().getId());
			if(ValidatorUtil.isNotEmpty(endereco)) {
				obj.setEnderecoFisico(endereco);
			}
		}
	}
	
	/**
	 * Método responsável pela atualização do endereço a partir do CEP via ajax
	 * @param event
	 * @throws NegocioException 
	 */
	public void atualizarEnderecoCEP(AjaxBehaviorEvent event) throws NegocioException {
		
		String token = authHelper.getAccessToken(getCurrentSession(false));
	
		try {
			servicoPessoa.carregarEndereco(obj.getCep(), obj.getEnderecoFisico(), token);
	
		} catch (Exception exception) {
			resetProgramaEnderecoFisico();
			addMensagemErroAjax("CEP não encontrado na base", event.getComponent().getClientId());
			exception.printStackTrace();
		}
	}
	
	/**
	 * Responsável por validar a adição um telefone do programa instituição de ensino
	 * @param e
	 * @return
	 */
	public boolean validateAdicionarTelefone(AjaxBehaviorEvent e){
		ListaMensagens lista = new ListaMensagens();
		
		Telefone telefone = programaInstituicaoEnsinoTelefone.getTelefone();
		
		ValidatorUtil.validateRequired(telefone.getCdArea(), "DDD", lista);
		if(ValidatorUtil.validateRequired(telefone.getNrTelefone(), "Telefone", lista)){
			if(telefone.getNrTelefone().length() < 8){
				lista.addErro("O campo telefone deve ter pelo menos 8 números");
			}
		}
		
		if(lista.isEmpty()){
			for(ProgramaInstituicaoEnsinoTelefone p : obj.getProgramaInstituicaoEnsinoTelefone()){
				
				String cdArea = p.getTelefone().getCdArea() !=null ? p.getTelefone().getCdArea().trim() : "";
				String nrTelefone = p.getTelefone().getNrTelefone() !=null ? p.getTelefone().getNrTelefone().trim() : "";
				String dsRamal = p.getTelefone().getDsRamal() !=null ? p.getTelefone().getDsRamal().trim() : "";
				
				if(telefone.getCdArea().trim().equalsIgnoreCase(cdArea)){
					if(telefone.getNrTelefone().trim().equalsIgnoreCase(nrTelefone)){
						if(telefone.getDsRamal().trim().equalsIgnoreCase(dsRamal)){
							lista.addErro("O telefone informado já foi adicionado.");
						}
					}
				}
				
			}
		}
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
		}
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por adicionar um telefone do programa instituição de ensino
	 * @param e
	 */
	public void adicionarTelefone(AjaxBehaviorEvent e){
		
		if(!validateAdicionarTelefone(e)){
			return;
		}
		
		programaInstituicaoEnsinoTelefone.setProgramaInstituicaoEnsino(obj);
		programaInstituicaoEnsinoTelefone.setInstituicaoEnsino(obj.getInstituicaoEnsino());
		
		obj.getProgramaInstituicaoEnsinoTelefone().add(programaInstituicaoEnsinoTelefone);
		
		resetProgramaInstituicaoEnsinoTelefone();
		
	}

	/**
	 * Responsável por remover um telefone do programa instituição de ensino
	 * @param index
	 */
	public void removerTelefone(int index){
		
		if(obj.getProgramaInstituicaoEnsinoTelefoneRemovidos() == null){
			obj.setProgramaInstituicaoEnsinoTelefoneRemovidos(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
		}
		
		if(index >= 0 && index < obj.getProgramaInstituicaoEnsinoTelefone().size()){
			ProgramaInstituicaoEnsinoTelefone removed = obj.getProgramaInstituicaoEnsinoTelefone().remove(index);
			if(removed.getId() > 0){
				obj.getProgramaInstituicaoEnsinoTelefoneRemovidos().add(removed);
			}
		}
		
	}
	
	/**
	 * Método que retorna se o faz está com todos os campos preenchidos.
	 * @return
	 */
	public boolean isFaxPreenchido(){
		return (obj.getFax().getId() > 0 || (
						(!ValidatorUtil.isEmpty(obj.getFax().getDdd()) && !ValidatorUtil.isEmpty(obj.getFax().getNumero()))
						&& (obj.getFax().getNumero().length()>=8)
						
					)
			   );
	}
	
	public void adicionarPeriodo(AjaxBehaviorEvent e){
		ListaMensagens lista = new ListaMensagens();
		
		ProgramaIesPeriodo p = periodo;
		if( p == null )
			return;
		
		ValidatorUtil.validateRequired(p.getDataInclusao(), "Início", lista);
		
		if(p.getDataExclusao()!=null)
			ValidatorUtil.validaOrdemTemporalDatas(p.getDataInclusao(), p.getDataExclusao(), true, "Período", lista);
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
			return;
		}
		
		if(obj.getPeriodos() == null)
			obj.setPeriodos(new ArrayList<ProgramaIesPeriodo>());
		
		obj.getPeriodos().add(p);
		
		ordenarDatas(obj.getPeriodos());
		
		periodo = new ProgramaIesPeriodo();
	}
	
	private void ordenarDatas(List<ProgramaIesPeriodo> perioIes){
		Collections.sort(perioIes, new Comparator<ProgramaIesPeriodo>() {
			@Override
			public int compare(ProgramaIesPeriodo o1, ProgramaIesPeriodo o2) {
				return o1.getDataInclusao().compareTo(o2.getDataInclusao());
			}
		});
	}
	
	public void removerPeriodo(int index){
		if(obj.getPeriodosRemovidos() == null){
			obj.setPeriodosRemovidos(new ArrayList<ProgramaIesPeriodo>());
		}
		
		if(index >= 0 && index < obj.getPeriodos().size()){
			ProgramaIesPeriodo removed = obj.getPeriodos().remove(index);
			if(removed.getId() > 0){
				obj.getPeriodosRemovidos().add(removed);
			}
		}
	}
	
	/**
	 * Método que é chamado ao se adicionar um fax aos dados do programa instituição de ensino.
	 * @param e
	 */
	public void adicionarFax(AjaxBehaviorEvent e){
		ListaMensagens lista = new ListaMensagens();
		
		Telefone fax = obj.getFax().getTelefone();
		
		ValidatorUtil.validateRequired(fax.getCdArea(), "DDD", lista);
		if(ValidatorUtil.validateRequired(fax.getNrTelefone(), "FAX", lista)){
			if(fax.getNrTelefone().length() < 8){
				lista.addErro("O campo FAX deve ter pelo menos 8 números");
			}
		}
		
		if(!lista.isEmpty()){
			addMensagensAjax(lista, e.getComponent().getClientId());
		}
	}
	
	
	
	/**
	 * 
	 * @param fax
	 */
	public void removerFax(ProgramaInstituicaoEnsinoTelefone fax){
		if(obj.getProgramaInstituicaoEnsinoTelefoneRemovidos() == null){
			obj.setProgramaInstituicaoEnsinoTelefoneRemovidos(new ArrayList<ProgramaInstituicaoEnsinoTelefone>());
		}
		if(fax!=null && fax.getId()>0)
			obj.getProgramaInstituicaoEnsinoTelefoneRemovidos().add(fax);
		
		resetFax();
		
	}

	public ProgramaInstituicaoEnsinoTelefone getProgramaInstituicaoEnsinoTelefone() {
		return programaInstituicaoEnsinoTelefone;
	}

	public void setProgramaInstituicaoEnsinoTelefone(
			ProgramaInstituicaoEnsinoTelefone programaInstituicaoEnsinoTelefone) {
		this.programaInstituicaoEnsinoTelefone = programaInstituicaoEnsinoTelefone;
	}

	public ProgramaIesPeriodo getPeriodo() {
		return periodo;
	}

	public void setPeriodo(ProgramaIesPeriodo periodo) {
		this.periodo = periodo;
	}
	

}
