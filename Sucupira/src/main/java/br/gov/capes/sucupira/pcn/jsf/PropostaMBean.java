package br.gov.capes.sucupira.pcn.jsf;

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
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;

/**
 * MBean responsável pelas consultas gerais referentes a proposta
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PropostaMBean extends PortalPublicoMBean<PropostaPrograma>{
	
	private int index;
	
	private int indexAnterior;
	
	/** Indica a aba atual selecionada */
	private Aba aba;
	
	/** Indica as abas presentes no caso de uso do cadastro de uma proposta de 
	 * programa/curso */
	private List<Aba> abas;
	
	/**
	 * Construtor padrão
	 */
	public PropostaMBean(){
		
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		
		obj = new PropostaPrograma();
		index = 0;
		indexAnterior = 0;
		aba = null;
		
		try {
			inicializaMBeans();
		} catch (DAOException | ConfiguracaoAmbienteException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 
	 * @return
	 * @throws ArqException
	 */
	public AbstractPropostaMBean getMbean() throws ArqException {
		if(!(aba.getMbean() instanceof PropostaProgramaMBean)){
			abas.get(indexAnterior).getMbean().iniciar();
			return abas.get(indexAnterior).getMbean();
		}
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
		abas = new ArrayList<Aba>();
		
		abas.add(new Aba(BeanUtil.getBean(PropostaProgramaCursosMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaIesMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaPoloMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaCaracterizacaoMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaContextualizacaoMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaAreasLinhasMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaCursosMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaDisciplinasMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaDocentesMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaProducoesMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaProjetosMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaDocentesDisciplinasMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(PropostaAtividadesDocentesMBean.class)));
		
		List<MetadadosPrograma> metadados = new ArrayList<MetadadosPrograma>();
		
		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoCursosNovos();
		if(formulario != null && formulario.getMetadados() != null)
			metadados = formulario.getMetadados();
		
		for(MetadadosPrograma m : metadados){
			AbstractPropostaMBean mbean = getInjecaoBean(new PropostaProgramaMBean()); 
			mbean.setTitulo(m.getNmItemPropostaPrograma());
			((PropostaProgramaMBean)mbean).setMetadado(m);
			abas.add(new Aba(mbean));
		}
		
		abas.add(new Aba(BeanUtil.getBean(PropostaDocumentoMBean.class)));
		abas.add(new Aba(BeanUtil.getBean(FinalizacaoPropostaMBean.class)));
		
		for (Aba a : abas) {
			a.getMbean().setPropostaMBean(this);
		}
	}
	
	/**
	 * Responsável por iniciar o caso de uso de cadastro de proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws ArqException 
	 */
	public String iniciar(PropostaPrograma proposta) throws ArqException{
		reset();
		
		if (proposta.getSituacao().getTipo().isEmDiligenciaTecnica()){
			
			abas = new ArrayList<Aba>();
			Aba abaDoc = new Aba(BeanUtil.getBean(PropostaDocumentoMBean.class));
			abaDoc.getMbean().addMensagemAviso("Para propostas com situação EM DILIGÊNCIA TÉCNICA, fica disponível "
					+ "apenas a opção de alteração de documentos. Para visualizar outros dados, "
					+ "por favor utilizar a opção correspondente na listagem das propostas.");
			abas.add(new Aba(BeanUtil.getBean(PropostaDocumentoMBean.class)));
				
		}
		
		obj = proposta;
		
		int i = 0;
		for(Aba aba : abas){
			aba.getMbean().setAtivo(false);
			aba.getMbean().setProposta(obj);
			aba.setOrdem(i++);
		}
		
		aba = abas.get(0);
		
		aba.getMbean().setProposta(obj);
		abas.set(0, aba);
		
		return redirect(aba.getMbean().iniciar());
	}
	
	/**
	 * Responsável por ir para o próximo passo do fluxo do cadastro.
	 * 
	 * @param aba
	 * @return
	 * @throws ArqException
	 */
	public String proximo(Aba aba) throws ArqException{
		obj = aba.getMbean().getProposta();
		
		aba.getMbean().setErros(new ListaMensagens());
		
		aba.getMbean().cadastrar();
		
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
		
		this.aba.getMbean().setProposta(obj);
		
		return this.aba.getMbean().iniciar();
	}
	
	/**
	 * Responsável por voltar ao passo anterior do cadastro
	 * 
	 * @param aba
	 * @return
	 * @throws ArqException
	 */
	public String voltar(Aba aba) throws ArqException{
		obj = aba.getMbean().getProposta();
		
		index = abas.indexOf(aba);
		
		abas.set(index, aba);
		
		indexAnterior = index;
		
		--index;
		
		if(index >= 0){
			abas.get(index).getMbean().setProposta(obj);
			this.aba = abas.get(index);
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
	 */
	public String mudarAba(long index) throws ArqException{
		aba.getMbean().setErros(new ListaMensagens());
		
		indexAnterior = this.index;
		this.index = (int)index;
		
		aba = abas.get(this.index);
		aba.getMbean().setProposta(obj);
		
		abas.set(this.index, aba);
		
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
	
	public String getTitulo(){
		return aba.getTitulo();
	}

	public List<Aba> getAbas() {
		return abas;
	}

	public Aba getAba() {
		return aba;
	}

	public void setAba(Aba aba) {
		this.aba = aba;
	}

}
