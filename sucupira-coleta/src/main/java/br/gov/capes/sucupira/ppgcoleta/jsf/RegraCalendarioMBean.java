package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraCalendarioDao;
import br.gov.capes.sucupira.ppgcoleta.dao.RegraVerificacaoDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraCalendario;
import br.gov.capes.sucupira.ppgcoleta.dominio.RegraVerificacao;
import br.gov.capes.sucupira.ppgcoleta.negocio.ProcessadorRegraCalendario;

/**
 * Bean responsável pelo associação das regras de verificação ao calendário.
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@SessionScoped
public class RegraCalendarioMBean extends ProgramaIesMBean<RegraCalendario>{

	/** Transação */
	private final static String TRANSACAO_ASSOCIAR = "gestaoPlanejamento.regrasVerificacaoInformacoes.associar";
	
	/** páginas para o CRUD */
	public final static String INDEX = "/gestao_planejamento/index";
	public final static String CADASTRO = "/gestao_planejamento/regraCalendario/formRegraCalendario";
	
	/** Responsável por persistir os dados de regra de calendário */
	@Inject
	private ProcessadorRegraCalendario processador;
	
	/** Lista de regras de verificação */
	private List<RegraVerificacao> regrasVerificacao;
	
	/** Lista de regras de calendário */
	private List<RegraCalendario> regrasCalendario;
	
	/** Indica as regras de verificação */
	private RegraVerificacao regraVerificacao;
	
	/** Indica o calendário */
	private CalendarioEvento calendario;
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new RegraCalendario();
		regraVerificacao = new RegraVerificacao();
		calendario = new CalendarioEvento();
		regrasVerificacao = new ArrayList<RegraVerificacao>();
		regrasCalendario = new ArrayList<RegraCalendario>();
	}
	
	/**
	 * Inicia o cadastro
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preCadastrar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO_ASSOCIAR);
		reset();
		
		calendario = new CalendarioEvento();
		
		setRegrasVerificacao(getRegrasFiltradas());
		regrasCalendario = getDao(RegraCalendarioDao.class).findBySituacao(true);
		
		return CADASTRO;
	}
	
	/**
	 * Retorna as regras associadas
	 *  
	 * @return
	 */
	private List<RegraVerificacao> getRegrasFiltradas() {
		List<RegraVerificacao> regras = getDao(RegraVerificacaoDao.class).findBySituacaoTipo(true, RegraVerificacao.TIPO_ERRO);
		
		List<RegraVerificacao> regrasRetorno = new ArrayList<>(); 
		for(RegraVerificacao rv : regras){
			boolean inserir = true;
			rv.setPossuiParametro(rv.getTxOperacao().contains("@"));
			
			if(rv.isPossuiParametro()){
				String[] splitUp = rv.getTxOperacao().split("@");
				if(splitUp.length > 1){
					for(int i = 1; i<splitUp.length; i++){
						int idxLastAspa = splitUp[i].indexOf("'");
						if(!("@"+splitUp[i].substring(0, idxLastAspa).toLowerCase()).equals(RegraCalendario.PARAMETRO_PROGRAMA.toLowerCase()) && 
								!("@"+splitUp[i].substring(0, idxLastAspa).toLowerCase()).equals(RegraCalendario.PARAMETRO_CALENDARIO.toLowerCase())) {
							
							inserir = false;
							break;
						}
					}
				}
			}else
				inserir = false;
			
			if(inserir)
				regrasRetorno.add(rv);
		}
		
		return regrasRetorno;
	}
	
	/**
	 * Adiciona as regras de verificação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String adicionarRegra() throws DAOException{
		checkTransacao(TRANSACAO_ASSOCIAR);
		
		regraVerificacao = getGenericDao().findByPrimaryKey(regraVerificacao);
		
		if(!validate())
			return "";
		
		RegraCalendario addRegra = new RegraCalendario();
		addRegra.setCalendarioEvento(calendario);
		addRegra.setInAtivo(true);
		addRegra.setRegraVerificacao(CloneUtil.clone(regraVerificacao));
		
		processador.cadastrar(addRegra);
		
		regrasCalendario.add(addRegra);
		
		addMensagemInformacao("Regra de Verificação adicionada com sucesso.");
		
		return CADASTRO;
	}
	
	/**
	 * Remove uma regra de verificação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String removerRegra() throws DAOException{
		checkTransacao(TRANSACAO_ASSOCIAR);
		
		long idRegra = getParameterLong("id_regra_calendario");
		
		obj = getGenericDao().findByPrimaryKey(RegraCalendario.class, idRegra);
		processador.remover(obj);
		
		for(RegraCalendario rc : regrasCalendario){
			if(rc.getId() == obj.getId()){
				regrasCalendario.remove(rc);
				break;
			}
		}
		
		addMensagemInformacao("Regra de Verificação foi desassociada com sucesso.");
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por visualizar uma regra de calendário
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_ASSOCIAR);
		
		long idRegra = getParameterLong("id_regra");
		
		obj = getGenericDao().findByPrimaryKey(RegraCalendario.class, idRegra);
	}
	
	/**
	 * Retorna uma lista de regras validadas
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(regraVerificacao, "Regra de Verificação", lista);
		
		if(regraVerificacao == null)
			regraVerificacao = new RegraVerificacao();
		
		if(lista.isEmpty()){
			for(RegraCalendario rc :regrasCalendario){
				if(rc.getRegraVerificacao().getId() == regraVerificacao.getId()){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Regra de Verificação");
					break;
				}
			}
		}
		
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	/**
	 * Ativa ou desativa uma regra de negócio
	 * 
	 * @throws DAOException
	 */
	public void ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO_ASSOCIAR);
		
		long idRegraCalendario = getParameterLong("id_regra_calendario");
		
		for(RegraCalendario rc : regrasCalendario){
			if(rc.getId() == idRegraCalendario){
				rc.setInAtivo(!rc.isInAtivo());
				
				processador.ativarDesativar(rc);
				
				if(rc.isInAtivo())
					addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Regra de Verificação");
				else
					addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Regra de Verificação");
			}
		}
	}
	
	/**
	 * Retorna o texto de ajuda o caso de uso
	 * 
	 * @return
	 */
	public String getTextoExplicativo(){
		return "O combo de regra de verificação será preenchido somente por regras ativas do tipo Erro. " +
				"Além disso, as regras devem possuir obrigatoriamente e exclusivamente os parâmetros " +
				"'@idPrograma' e '@idCalendario' dentro da operação para que sejam inseridas no combo.";
	}

	public List<SelectItem> getRegrasVerificacao() throws Exception {
		return toSelectItens(regrasVerificacao, "id", "nome");
	}

	public void setRegrasVerificacao(List<RegraVerificacao> regrasVerificacao) {
		this.regrasVerificacao = regrasVerificacao;
	}

	public List<RegraCalendario> getRegrasCalendario() {
		return regrasCalendario;
	}

	public void setRegrasCalendario(List<RegraCalendario> regrasCalendario) {
		this.regrasCalendario = regrasCalendario;
	}

	public RegraVerificacao getRegraVerificacao() {
		return regraVerificacao;
	}

	public void setRegraVerificacao(RegraVerificacao regraVerificacao) {
		this.regraVerificacao = regraVerificacao;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}
}
