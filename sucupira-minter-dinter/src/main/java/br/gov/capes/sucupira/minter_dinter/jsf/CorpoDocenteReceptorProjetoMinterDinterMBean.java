package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.jsf.CadastrarPessoa;
import br.gov.capes.sucupira.minter_dinter.dao.DadosInstituicoesProjetoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteDisciplinaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.QuantitativoDocenteMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteDisciplinaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.DocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.QuantitativoDocenteMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCorpoDocenteReceptorProjetoMinterDinter;

/**
 * MBean responsável pelas informações do corpo docente receptor do projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@ConversationScoped
public class CorpoDocenteReceptorProjetoMinterDinterMBean extends AbstractCadastroProjetoMinterDinterMBean<DocenteMinterDinter> {

	private final static String FORM = "/gestao_minter_dinter/cadastro/formCorpoDocenteReceptorMinterDinter";
	
	private final static String FORM_PUBLICO = "/public/minter_dinter/formCorpoDocenteReceptorMinterDinter";
	
	private final static String VIEW = "/gestao_minter_dinter/cadastro/viewCorpoDocenteReceptorMinterDinter";
	
	@EJB
	private ProcessadorCorpoDocenteReceptorProjetoMinterDinter processador;
	
	@Inject
	private CadastrarPessoa componente;
	
	/** Lista com os docentes da ies receptora */
	private List<DocenteMinterDinter> docentesReceptora;
	
	/** Indica se o docente esta sendo alterado */
	private boolean alterar;
	
	/** Docente utilizado na visualização */
	private DocenteMinterDinter docenteView;
	
	/** Quantidade de horas de dedicação semanal à ies e ao programa */
	private long qtHorasIes, qtHorasPrograma;
	
	/** Ids com os docentes que não podem ser removidos */
	private List<Long> idsDocentesNaoRemoviveis;
	
	/** Representa o Identificador Registrado do docente na ies receptora */
	private IdentificadorRegistrado irDocente;
	
	/** Quantitativo do docente minter/dinter */
	private QuantitativoDocenteMinterDinter quantitativo1;
	
	/** Quantitativo do docente minter/dinter */
	private QuantitativoDocenteMinterDinter quantitativo2;
	
	/** Quantitativo do docente minter/dinter */
	private QuantitativoDocenteMinterDinter quantitativo3;
	
	private InstituicaoEnsino iesReceptora;
	
	public void reset() throws DAOException{
		obj = new DocenteMinterDinter();
		obj.inicializarDados();
		alterar = false;
		docenteView = new DocenteMinterDinter();
		qtHorasIes = 0;
		qtHorasPrograma = 0;
		irDocente = new IdentificadorRegistrado();
		irDocente.setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		quantitativo1 = new QuantitativoDocenteMinterDinter();
		quantitativo1.setAnoBase(getAnoAtual());
		quantitativo2 = new QuantitativoDocenteMinterDinter();
		quantitativo2.setAnoBase(getAnoAtual()-1);
		quantitativo3 = new QuantitativoDocenteMinterDinter();
		quantitativo3.setAnoBase(getAnoAtual()-2);
		
		componente.reset();
		componente.setBuscarCorporativo(true);
	}

	@Override
	public String getTitulo() {
		return "Corpo Docente na Receptora";
	}

	@Override
	public String iniciar() throws ArqException {
		reset();
		
		iesReceptora = getDao(DadosInstituicoesProjetoMinterDinterDao.class).findInstituicaoReceptoraByProjeto(projeto.getId());
		docentesReceptora = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(projeto.getId());
		idsDocentesNaoRemoviveis = new ArrayList<Long>();
		
		if (ValidatorUtil.isNotEmpty(docentesReceptora)) {
			
			Map<Long,PessoaFisica> pfs = getDao(PessoaDao.class).findPessoaFisicabyIds(SucupiraUtil.getIdsObjetos(docentesReceptora, "pessoaFisica.id"));
			Map<Long, String> emails = getDao(CorreioEletronicoDao.class).emailPrincipalContato(SucupiraUtil.getIdsObjetos(docentesReceptora, "pessoaFisica.id"), 
					TipoFinalidadeEndereco.CONTATO);
			Map<Long, IdentificadorRegistrado> irs = getDao(IdentificadorRegistradoDao.class).findIdentificadorByPessoaTipoDocumento(SucupiraUtil.getIdsObjetos(docentesReceptora, "pessoaFisica.id"),
					TipoIdentificadorRegistrado.CPF,TipoIdentificadorRegistrado.PASSAPORTE);
			
			Map<Long,List<QuantitativoDocenteMinterDinter>> mapaQuantitativos = getDao(QuantitativoDocenteMinterDinterDao.class)
					.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docentesReceptora));
			Map<Long, List<DocenteDisciplinaMinterDinter>> docentesDisciplinas = getDao(DocenteDisciplinaMinterDinterDao.class)
					.findByDocentesMinterDinter(SucupiraUtil.getIdsObjetos(docentesReceptora));
			
			for (DocenteMinterDinter d : docentesReceptora){
				d.setPessoaFisica(pfs.get(d.getPessoaFisica().getId()));
				d.getPessoaFisica().setIdentificadorRegistrado(irs.get(d.getPessoaFisica().getId()));
				d.getPessoaFisica().setCorreioEletronico(new CorreioEletronico(emails.get(d.getPessoaFisica().getId())));
				
				if (mapaQuantitativos.containsKey(d.getId()))
					d.setQuantitativos(mapaQuantitativos.get(d.getId()));
				else
					d.setQuantitativos(QuantitativoDocenteMinterDinter.construirQuantitativos());
			}
			
			if(ValidatorUtil.isNotEmpty(docentesDisciplinas))
				idsDocentesNaoRemoviveis.addAll(docentesDisciplinas.keySet());
		}
				
		if (!ValidatorUtil.isEmpty(idsDocentesNaoRemoviveis))
			addMensagemAviso("Algum(ns) Docente(s) selecionado(s) possui(em) vínculo(s) com disciplina(s)," +
					" e não pode(m) ser alterado(s) até que esse(s) vínculo(s) seja(m) desfeito(s).");
		
		if (getUsuarioLogado() != null)
			return FORM;
		else
			return FORM_PUBLICO;
	}

	@Override
	public ListaMensagens validate() throws ArqException {
//		erros = new ListaMensagens();
		
//		List<DocenteMinterDinter> docentesProjeto = getDao(DocenteMinterDinterDao.class).findDocentesReceptoraByProjeto(projetoMBean.getObj().getId());

//		if (!projetoMBean.getObj().isInternacional() && ValidatorUtil.isEmpty(docentesProjeto))
//			erros.addErro("É necessário informar pelo menos um Docente");
		
		return new ListaMensagens();
	}

	@Override
	public String cadastrar() throws ArqException {
		
		processador.cadastrar(projeto, docentesReceptora);
		
		return null;
	}
	
	public void atualizaDadosIR(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
		
		PessoaFisica pessoa = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(irDocente.getNumeroIdentificadorRegistrado(), irDocente.getTipoIdentificadorRegistrado().getId());
		if (ValidatorUtil.isEmpty(pessoa)){
			return;
		}
		
		reset();
		obj.setPessoaFisica(pessoa);
		obj.getPessoaFisica().setCorreioEletronico(new CorreioEletronico());
		obj.getPessoaFisica().getCorreioEletronico().setDsCorreioEletronico(getDao(CorreioEletronicoDao.class).findEmailPrincipal(pessoa.getId()));

	}
	
	public String cancelarAlterar() throws DAOException{
		
		reset();
		
		return null;
	}
	
	public void visualizar(DocenteMinterDinter docente) throws DAOException{
		objView = docente;
		
	}
	
	public ListaMensagens validateInserir(){
		ListaMensagens lista = new ListaMensagens();
		
		if (obj.getPessoaFisica().getId() != 0){
			for (DocenteMinterDinter doc : docentesReceptora){
				if (doc.getPessoaFisica().getId() == obj.getPessoaFisica().getId())
					lista.addErro("O Docente informado já foi adicionado");
			}
		} else if (obj.getPessoaFisica().getIdentificadorRegistrado() == null){ 
			lista.addErro("É necessário informar algum documento identificador para inserir o docente.");
		} else {
			
			if (ValidatorUtil.isEmpty(obj.getPessoaFisica().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())){
				
				lista.addErro("É necessário informar algum documento identificador para inserir o docente.");
				
			} else {
				
				ValidatorUtil.validateRequired(obj.getPessoaFisica().getNmPessoa(),"Nome",lista);
				ValidatorUtil.validateRequired(obj.getPessoaFisica().getDtNascimento(),"Data de Nascimento",lista);
				ValidatorUtil.validateRequired(obj.getPessoaFisica().getTpGenero(),"Sexo",lista);
				ValidatorUtil.validateRequired(obj.getPessoaFisica().getPais(),"Nacionalidade",lista);
				ValidatorUtil.validateRequired(obj.getPessoaFisica().getCorreioEletronico().getDsCorreioEletronico(),"E-mail institucional",lista);
				ValidatorUtil.validateEmail(obj.getPessoaFisica().getCorreioEletronico().getDsCorreioEletronico(), lista);
				for (DocenteMinterDinter doc : docentesReceptora){
					if (doc.getPessoaFisica().getId() == obj.getPessoaFisica().getId() 
							&& doc.getPessoaFisica().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()
								.equals(obj.getPessoaFisica().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
						lista.addErro("O Docente informado já foi adicionado");
				}
			}
			
		}
		
		addMensagens(lista);
		
		return lista;
		
	}
	
	public String inserir() throws ArqException{
		
		if (!validateInserir().isEmpty())
			return null;
		
		obj.setProposta(projeto);
		obj.setDocenteIesPromotora(false);
		obj.setIes(iesReceptora);
		obj.setQuantitativos(new ArrayList<QuantitativoDocenteMinterDinter>());
		obj.getQuantitativos().add(quantitativo1);
		obj.getQuantitativos().add(quantitativo2);
		obj.getQuantitativos().add(quantitativo3);
	
		docentesReceptora.add(obj);
		addMensagemInformacao("Docente adicionado com sucesso.");
		reset();
		return null;
	}
	
	public String remover(DocenteMinterDinter docente) throws DAOException{
		
		int index = -1;
		for (int i = 0; i < docentesReceptora.size(); i++){
			if (docentesReceptora.get(i).getPessoaFisica().getId() == docente.getPessoaFisica().getId()){
				index = i;
				break;
			}
		}
		
		if (index < 0){
			addMensagemErro("Não foi possível remover o docente selecionado, pois o mesmo não existe mais na listagem.");
			return null;
		}
		
		docentesReceptora.remove(index);
		
		alterar = false;
		
		addMensagemInformacao("Docente foi removido com sucesso.");
				
		return null;
	}
	
	public String alterar() throws DAOException{
		
		int index = -1;
		for (int i = 0; i < docentesReceptora.size(); i++){
			if (docentesReceptora.get(i).getPessoaFisica().getId() == obj.getPessoaFisica().getId()){
				index = i;
				break;
			}
		}
		
		if (index < 0){
			addMensagemErro("Não foi possível alterar o docente selecionado, pois o mesmo não existe mais na listagem.");
			return null;
		}
		
		docentesReceptora.set(index,obj);
		addMensagemInformacao("Docente foi alterado com sucesso.");
		reset();
		
		return null;
	}
	
	public String preAlterar(DocenteMinterDinter docente) throws DAOException, ConfiguracaoAmbienteException{
		
		reset();
		alterar = true;
		
		for (int i = 0; i < docentesReceptora.size(); i++){
			if (docentesReceptora.get(i).getPessoaFisica().getId() == docente.getPessoaFisica().getId()){
				obj = CloneUtil.cloneCloneable(docentesReceptora.get(i));
				break;
			}
		}
		
		componente.setIdentificador(obj.getPessoaFisica().getIdentificadorRegistrado());
		componente.preencherPessoa(obj.getPessoaFisica());
		componente.setExistePessoa(true);
		
		for (QuantitativoDocenteMinterDinter quantitativo : obj.getQuantitativos()){
			if (quantitativo.getAnoBase() == getAnoAtual())
				quantitativo1 = quantitativo;
			else if (quantitativo.getAnoBase() == getAnoAtual()-1)
				quantitativo2 = quantitativo;
			else if (quantitativo.getAnoBase() == getAnoAtual()-2)
				quantitativo3 = quantitativo;
		}
				
		return null;
	}

	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}
	
	public boolean isExibirOrcid() {
		return !isAlterar() 
					|| isAlterar() && obj.getPessoaFisica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isORCID();
	}

	public DocenteMinterDinter getDocenteView() {
		return docenteView;
	}

	public void setDocenteView(DocenteMinterDinter docenteView) {
		this.docenteView = docenteView;
	}

	public List<DocenteMinterDinter> getDocentesReceptora() {
		return docentesReceptora;
	}

	public void setDocentesReceptora(List<DocenteMinterDinter> docentesReceptora) {
		this.docentesReceptora = docentesReceptora;
	}

	public long getQtHorasIes() {
		return qtHorasIes;
	}

	public void setQtHorasIes(long qtHorasIes) {
		this.qtHorasIes = qtHorasIes;
	}

	public long getQtHorasPrograma() {
		return qtHorasPrograma;
	}

	public void setQtHorasPrograma(long qtHorasPrograma) {
		this.qtHorasPrograma = qtHorasPrograma;
	}

	public List<Long> getIdsDocentesNaoRemoviveis() {
		return idsDocentesNaoRemoviveis;
	}

	public void setIdsDocentesNaoRemoviveis(List<Long> idsDocentesNaoRemoviveis) {
		this.idsDocentesNaoRemoviveis = idsDocentesNaoRemoviveis;
	}

	public IdentificadorRegistrado getIrDocente() {
		return irDocente;
	}

	public void setIrDocente(IdentificadorRegistrado irDocente) {
		this.irDocente = irDocente;
	}

	public QuantitativoDocenteMinterDinter getQuantitativo1() {
		return quantitativo1;
	}

	public void setQuantitativo1(QuantitativoDocenteMinterDinter quantitativo1) {
		this.quantitativo1 = quantitativo1;
	}

	public QuantitativoDocenteMinterDinter getQuantitativo2() {
		return quantitativo2;
	}

	public void setQuantitativo2(QuantitativoDocenteMinterDinter quantitativo2) {
		this.quantitativo2 = quantitativo2;
	}

	public QuantitativoDocenteMinterDinter getQuantitativo3() {
		return quantitativo3;
	}

	public void setQuantitativo3(QuantitativoDocenteMinterDinter quantitativo3) {
		this.quantitativo3 = quantitativo3;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

}
