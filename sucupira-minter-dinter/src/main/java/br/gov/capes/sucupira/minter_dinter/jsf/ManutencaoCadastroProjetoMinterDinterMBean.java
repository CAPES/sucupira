package br.gov.capes.sucupira.minter_dinter.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável pelas operações realizadas no projeto minter/dinter
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class ManutencaoCadastroProjetoMinterDinterMBean extends SucupiraMBean<PropostaMinterDinter>{

	private int index;
	
	private int indexAnterior;
	
	/** Indica a aba atual selecionada */
	private AbaMinterDinter aba;
	
	/** Indica as abas presentes no caso de uso do cadastro de um projeto minter/dinter */
	private List<AbaMinterDinter> abas;
	
	/** Indica de o usuário está logado no portal público */
	private boolean usuarioPublico;
	
	public ManutencaoCadastroProjetoMinterDinterMBean(){
		usuarioPublico = false;
	}
	
	/**
	 * 
	 * @return
	 * @throws ArqException
	 */
	public AbstractCadastroProjetoMinterDinterMBean getMbean() throws ArqException {
		return abas.get(index).getMbean();
	}
	
	/**
	 * Responsável por inicializar a lista de MBeans do caso de uso de cadastro de proposta
	 * 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	@PostConstruct
	public void inicializaMBeans() throws DAOException, ConfiguracaoAmbienteException{
		abas = new ArrayList<AbaMinterDinter>();
		
		abas.add(new AbaMinterDinter(BeanUtil.getBean(DadosInstituicoesProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(IdentificacaoProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(CoordenacaoPromotoraProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(CoordenacaoReceptoraProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(DescricaoProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(PlanoAcademicoProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(AreasConcentracaoProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(CorpoDocentePromotorProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(CorpoDocenteReceptorProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(DisciplinasProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(DisciplinaAreaProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(DocenteDisciplinaProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(OrientacaoProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(InfraestruturaProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(CronogramaProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(AnexosProjetoMinterDinterMBean.class)));
		abas.add(new AbaMinterDinter(BeanUtil.getBean(FinalizacaoProjetoMinterDinterMBean.class)));
	}
	
	/**
	 * Responsável por iniciar o caso de uso do projeto minter/dinter
	 * @param projeto
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String iniciar(PropostaMinterDinter projeto) throws ArqException, ConfiguracaoAmbienteException{

		if (usuarioPublico && getUsuarioLogado() != null){
			addMensagemErro("Existe, no momento, um usuário logado no portal público do sistema (Minhas Propostas ou Meus Projetos). Por favor, faça o logout para continuar.");
			return null;
		}
		
		obj = projeto;
		obj.setSituacaoAnterior(getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(obj.getId()));
		
		int i = 0;
		
		if (isProjetoEmDiligenciaTecnica()) {

			abas = new ArrayList<AbaMinterDinter>();
			abas.add(new AbaMinterDinter(BeanUtil.getBean(AnexosProjetoMinterDinterMBean.class)));
			abas.add(new AbaMinterDinter(BeanUtil.getBean(FinalizacaoProjetoMinterDinterMBean.class)));
			
			abas.get(0).getMbean().addMensagemAviso("Para projetos com situação EM DILIGÊNCIA TÉCNICA, fica disponível "
					+ "apenas a opção de alteração de documentos. Para visualizar outros dados, "
					+ "por favor utilizar a opção correspondente na listagem dos projetos.");
		} else if(obj.getSituacao().getTipo().isEmDiligenciaDocumental() 
					|| obj.getSituacao().getTipo().isDiligenciaDocumentalRetornada()) {
			
			obj.setSituacao(getGenericDao().findByPrimaryKey(obj.getSituacao()));
			
			abas = new ArrayList<AbaMinterDinter>();
			abas.add(new AbaMinterDinter(BeanUtil.getBean(AnexosProjetoMinterDinterMBean.class)));
			abas.add(new AbaMinterDinter(BeanUtil.getBean(FinalizacaoProjetoMinterDinterMBean.class)));
			
			abas.get(0).setTitulo("Responder Diligência Documental");
			
			abas.get(0).getMbean().addMensagemAviso("Para projetos com situação EM DILIGÊNCIA DOCUMENTAL, fica disponível "
					+ "apenas a opção de responder à diligência. Para visualizar outros dados, "
					+ "por favor utilizar a opção correspondente na listagem dos projetos.");

		} else {
			inicializaMBeans();
		}
		
		for(AbaMinterDinter aba : abas){
			aba.getMbean().setAtivo(false);
			aba.getMbean().setProjeto(projeto);
			aba.getMbean().setDisabled(false);
			aba.setOrdem(i++);
			
		}
		
		aba = abas.get(0);
		aba.getMbean().setProjeto(obj);
		abas.set(0, aba);
		
		aba.getMbean().iniciarConversacao();
		return aba.getMbean().iniciar();
	}
	
	
	/**
	 * Responsável por ir para o próximo passo do fluxo do cadastro.
	 * 
	 * @param aba
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 */
	public String proximo(AbaMinterDinter aba) throws ArqException{
		
		if (usuarioPublico && getUsuarioLogado() != null){
			addMensagemErro("Um usuário está no momento logado no sistema. Por favor, faça o logout para continuar.");
			return null;
		}
		
		aba.getMbean().setErros(new ListaMensagens());
		
		aba.getMbean().cadastrar();

		aba.getMbean().finalizarConversacao();
		
		index = abas.indexOf(aba);
		
		abas.set(index, aba);
		
		indexAnterior = index;
		
		try{
			
			this.aba = abas.get(index+1);
			index++;
			
		}catch(IndexOutOfBoundsException e){
		//Caso o incremento no índice não esteja presente, trata a exceção colocando o índice da última aba. 
			this.aba = abas.get(indexAnterior);
		}
		
		this.aba.getMbean().setProjeto(obj);
		this.aba.getMbean().iniciarConversacao();
		return this.aba.getMbean().iniciar();
	}
	
	/**
	 * Responsável por voltar ao passo anterior do cadastro
	 * 
	 * @param aba
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String voltar(AbaMinterDinter aba) throws ArqException, ConfiguracaoAmbienteException{
		if ((aba.getMbean() instanceof AnexosProjetoMinterDinterMBean) && isProjetoEmDiligenciaTecnica()){
			aba.getMbean().addMensagemAviso("Para projetos com situação EM DILIGÊNCIA TÉCNICA, fica disponível "
					+ "apenas a opção de alteração de documentos. Para visualizar outros dados, "
					+ "por favor utilizar a opção correspondente na listagem dos projetos.");
			return null;
		}
		
		
		if (usuarioPublico && getUsuarioLogado() != null){
			addMensagemErro("Um usuário está no momento logado no sistema. Por favor, faça o logout para continuar.");
			return null;
		}
		
		aba.getMbean().finalizarConversacao();
		
		index = abas.indexOf(aba);
		
		abas.set(index, aba);
		
		indexAnterior = index;
		
		--index;
		
		if(index >= 0){
			abas.get(index).getMbean().setProjeto(obj);
			this.aba = abas.get(index);
			this.aba.getMbean().iniciarConversacao();
			return this.aba.getMbean().iniciar();
		}
		
		return null;
	}
	
	/**
	 * Responsável por voltar/avançar atráves de abas
	 * 
	 * @param index
	 * @return
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String mudarAba(long index) throws ArqException, ConfiguracaoAmbienteException{
		
		if (usuarioPublico && getUsuarioLogado() != null){
			addMensagemErro("Um usuário está no momento logado no sistema. Por favor, faça o logout para continuar.");
			return null;
		}
		
		aba.getMbean().setErros(new ListaMensagens());
		aba.getMbean().finalizarConversacao();
		
		indexAnterior = this.index;
		this.index = (int)index;
		
		aba = abas.get(this.index);
		aba.getMbean().setProjeto(obj);
		
		abas.set(this.index, aba);
		aba.getMbean().iniciarConversacao();
		return aba.getMbean().iniciar();
	}
	
	/**
	 * Indica se está na aba atual
	 * 
	 * @param index
	 * @return
	 */
	public boolean isAbaAtiva(int index) {
		return (aba != null && aba.getOrdem() == index);
	}

	public boolean isProjetoEmDiligenciaTecnica(){
		return obj.getSituacao().getTipo().isEmDiligenciaTecnica() || obj.getSituacaoAnterior().getTipo().isEmDiligenciaTecnica();
	}
	
	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public int getIndexAnterior() {
		return indexAnterior;
	}

	public void setIndexAnterior(int indexAnterior) {
		this.indexAnterior = indexAnterior;
	}

	public AbaMinterDinter getAba() {
		return aba;
	}

	public void setAba(AbaMinterDinter aba) {
		this.aba = aba;
	}

	public List<AbaMinterDinter> getAbas() {
		return abas;
	}

	public void setAbas(List<AbaMinterDinter> abas) {
		this.abas = abas;
	}

	public boolean isUsuarioPublico() {
		return usuarioPublico;
	}

	public void setUsuarioPublico(boolean usuarioPublico) {
		this.usuarioPublico = usuarioPublico;
	}
	
}
