package br.gov.capes.sucupira.coletaonline.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.PapelPessoaDao;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteBolsaDeclaratoriaDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.ProgramaFinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteBolsaDeclaratoria;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscenteBolsaDeclaratoria;

/**
 * MBean responsável por associar bolsas declaratórias ao discente
 * 
 * @author Jusabe Samuel
 *
 */
@Named("bolsaDeclaratoriaMBean")
@SessionScoped
public class BolsaDeclaratoriaMBean extends ProgramaIesMBean<Discente>{
	
	public final static String CADASTRO = "/coleta_online/discente/formBolsaDeclaratoria";
	
	private static final String TRANSACAO = "coletaOnline.discentes.gerenciar";
	
	private static final long CONS_NAC_DE_DESENVOLVIMENTO_CIENTIFICO_E_TECNOLOGICO = 494122;
	
	@EJB
	private ProcessadorDiscenteBolsaDeclaratoria processadorBolsa;
	
	/** Representa a sincronização do Discente com o Discente Legado */
	@Inject
	private ServicoDiscenteLegado servicoDiscenteLegado;
	
	private DiscenteBolsaDeclaratoria discenteBolsa;

	private List<PessoaBolsaLegado> bolsas;
	
	private List<DiscenteBolsaDeclaratoria> bolsasD;
	
	private List<SelectItem> financiadores;
	
	/**
	 * Responsável por resetar os dados do MBean
	 */
	public void resetDadosBolsa(){
		discenteBolsa = new DiscenteBolsaDeclaratoria();
		discenteBolsa.setRelacionamento(new RelacionamentoPessoa());
		discenteBolsa.getRelacionamento().setSuperPapel(new PapelPessoa());
	}
	
	/**
	 * Usado para preencher as variáveis necessárias para associação das bolsas
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String preAssociar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		long idDiscente = getParameterLong("id_discente");
		getGenericDao().checkExitencia(Discente.class, idDiscente);
		
		obj = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);
		
		iniciarOperacao();
		
		resetDadosBolsa();
			
		obj.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(obj.getId()));
		
		obj.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
		
		carregarBolsasDiscente();
		
		return CADASTRO;
	}

	/**
	 * Carrega todas as bolsas do discente em questão
	 * @throws DAOException
	 */
	private void carregarBolsasDiscente() throws DAOException {
		bolsasD = getDao(DiscenteBolsaDeclaratoriaDao.class).findBolsasByDiscente(obj.getId());
	}
	
	/**
	 * Valida os campos de preenchimento da bolsa
	 * 
	 * @param e
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(discenteBolsa.getRelacionamento().getSuperPapel(), "Financiador", lista);
		
		if(discenteBolsa.getDtInicioBolsa()!=null) {
			boolean isValid = ValidatorUtil.validateCampoDate(discenteBolsa.getDtInicioBolsa(), "Início da Bolsa", lista);
			if(!isValid)
				discenteBolsa.setDtInicioBolsa(null);
		}else{
			ValidatorUtil.validateRequiredData(discenteBolsa.getDtInicioBolsa(), "Início da Bolsa", lista);	
		}
		
		if(discenteBolsa.getDtFimBolsa()!=null) {
			boolean isValid = ValidatorUtil.validateCampoDate(discenteBolsa.getDtFimBolsa(), "Fim da Bolsa", lista);
			if(!isValid)
				discenteBolsa.setDtFimBolsa(null);
		}else{
			ValidatorUtil.validateRequiredData(discenteBolsa.getDtFimBolsa(), "Fim da Bolsa", lista);	
		}
		
		if(!isEmpty(discenteBolsa.getDtInicioBolsa())){
			ValidatorUtil.validaDataMaiorDataAtual(discenteBolsa.getDtInicioBolsa(), "Início da Bolsa", lista);
			
			if(discenteBolsa.getDtInicioBolsa().before(obj.getDataMatricula()))
				lista.addErro("Início da bolsa: data deve ser posterior ou igual à data de matrícula.");
			
			if(!isEmpty(discenteBolsa.getDtFimBolsa()))
				ValidatorUtil.validaOrdemTemporalDatas(discenteBolsa.getDtInicioBolsa(), discenteBolsa.getDtFimBolsa(), true, "Período da bolsa", lista);
		}
		
		if(discenteBolsa.getDtInicioBolsa() != null && discenteBolsa.getDtFimBolsa() != null && discenteBolsa.getId() == 0) {
			for(DiscenteBolsaDeclaratoria d : getDao(DiscenteBolsaDeclaratoriaDao.class).findBolsasByDiscente(obj.getId())) {
				if(CalendarUtil.isConcomitante(discenteBolsa.getDtInicioBolsa(), discenteBolsa.getDtFimBolsa(), d.getDtInicioBolsa(), d.getDtFimBolsa()))
					lista.addErro("O discente já possui uma bolsa declaratória associada no mesmo período informado.");
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Carrega os dados para alteração da bolsa
	 * @param bolsaParaAlterar
	 */
	public void preAlterarBolsa(DiscenteBolsaDeclaratoria bolsaParaAlterar){
		checkTransacao(TRANSACAO);
		discenteBolsa = CloneUtil.clone(bolsaParaAlterar);
		discenteBolsa.setRelacionamento(discenteBolsa.getRelacionamento().clone());
	}
	
	/**
	 * Adiciona uma bolsa a lista das bolsas
	 *  
	 * @param e
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String adicionarBolsa() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		if(!validate()){
			return null;
		}
		
		Date hoje = CalendarUtil.descartarHoras(new Date());
		if(discenteBolsa.getDtFimBolsa().after(hoje) || discenteBolsa.getDtFimBolsa().equals(hoje))
			discenteBolsa.setSituacaoBolsa(PessoaBolsaLegado.ATIVA);
		else
			discenteBolsa.setSituacaoBolsa(PessoaBolsaLegado.CANCELADA);
			
		discenteBolsa.getRelacionamento().setSuperPapel(getDao(PapelPessoaDao.class).findByPapelPessoa(discenteBolsa.getRelacionamento().getSuperPapel().getId()));
		discenteBolsa.setProgramaIes(getProgramaIesAtual());
		
		ProgramaFinanciador financiador = getDao(ProgramaFinanciadorDao.class).findByFinanciador(discenteBolsa.getRelacionamento().getSuperPapel().getId(), getProgramaAtual().getId());
		discenteBolsa.setProgramaFinanciador(financiador);
		
		processadorBolsa.associarBolsa(obj, discenteBolsa);
		
		resetDadosBolsa();
		
		carregarBolsasDiscente();
		
		addMensagemInformacao("Bolsa Declaratória associada ao discente com sucesso.");
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por remover uma bolsa
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String removerBolsa() throws DAOException{
		
		long idBolsa = getParameterLong("id_bolsa");
		
		if(idBolsa == 0){
			addMensagemErro("Não foi possível localizar a bolsa para remoção.");
			return null;
		}
		
		DiscenteBolsaDeclaratoria bolsa = getGenericDao().findByPrimaryKey(DiscenteBolsaDeclaratoria.class, idBolsa);
		
		processadorBolsa.removerBolsa(bolsa);
		
		carregarBolsasDiscente();
		
		resetDadosBolsa();
		
		addMensagemInformacao("Bolsa Declaratória removida com sucesso.");
		
		return CADASTRO;
	}
	
	public String cancelarOperacao() throws DAOException, ConfiguracaoAmbienteException, Exception{
		return getMBean(ManutencaoDiscenteMBean.class).iniciaListagem();
	}
	
	/**
	 * Autocomplete dos financiadores de acordo com o programa atual
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getFinanciadores() throws Exception{
		return financiadores = toSelectItens(getDao(FinanciadorDao.class).findByPrograma(getProgramaAtual().getId(), false, CONS_NAC_DE_DESENVOLVIMENTO_CIENTIFICO_E_TECNOLOGICO), "id", "descricaoNomeDocumento");
	}

	public DiscenteBolsaDeclaratoria getDiscenteBolsa() {
		return discenteBolsa;
	}

	public void setDiscenteBolsa(DiscenteBolsaDeclaratoria discenteBolsa) {
		this.discenteBolsa = discenteBolsa;
	}

	public List<PessoaBolsaLegado> getBolsas() {
		return bolsas;
	}

	public void setBolsas(List<PessoaBolsaLegado> bolsas) {
		this.bolsas = bolsas;
	}

	public List<DiscenteBolsaDeclaratoria> getBolsasD() {
		return bolsasD;
	}

	public void setBolsasD(List<DiscenteBolsaDeclaratoria> bolsasD) {
		this.bolsasD = bolsasD;
	}

}
