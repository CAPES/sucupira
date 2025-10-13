package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorQuantitativoDocente;

/**
 * 
 * ManagedBean responsável por controlar o fluxo do cadastro de quantitativo de 
 * docente (Atuação Acadêmica)
 * 
 * @author Thiago Adelino
 * 
 */
@Named
@SessionScoped
public class AtuacaoAcademicaDocenteMBean extends ProgramaIesMBean<QuantitativoDocente> {
	
	/** String que representa o caminho para a página de cadastro de QuantitativoDocente */
	public static final String CADASTRO_ATUACAO_ACADEMICA = "/coleta_online/manutencaoDocente/formAtuacaoAcademica";
	
	/** Representa o processamento e persistência do QuantitativoDocente*/
	@EJB
	private ProcessadorQuantitativoDocente processador;
	
	/** Representa a ação de cadastro do Docente */
	@Inject
	private CadastroDocenteMBean cadastroDocenteMBean;
	
	/** Representa o controle de afastamento do Docente */
	@Inject
	private DocenteAfastamentoMBean docenteAfastamentoMBean;
	
	/** Indica o docente do quantitativo */
	private Docente docente;
	
	/** Utilizado para auxiliar no cadastro do quantitativo */
	private DocenteRelacionamentoCategoria docenteRelCategoria;
	
	/** Ano para visualização dos quantitativos */
	private Integer ano;
	
	/** Indica os últimos quantitativos do docente */
	private List<QuantitativoDocente> ultimosQuantitativos;
	
	/**
	 * Responsável por iniciar o cadastro de quantitativo de docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarCadastroQuantitativoDocente() throws DAOException {
		checkTransacao("coletaOnline.docentes.gerenciar");

		obj = QuantitativoHelper.getQuantitativoAtualDocente(docente);
		
		if(obj == null)
			obj = new QuantitativoDocente();

		ano = CalendarUtil.getAnoAtual();
		
		buscarQuantitativo();
		
		return CADASTRO_ATUACAO_ACADEMICA;
	}
	

	/**
	 * Responsável por recuperar o quantitativo do Docente em um determinado ano
	 * 
	 * @throws DAOException
	 */
	public void buscarQuantitativo() throws DAOException{
		if (ano <= 0){
			erros = new ListaMensagens();
			ValidatorUtil.validateRequired(ano, "Ano", erros);
			addMensagensAjax(erros, null);
			return;
		}
		
		if(ano > CalendarUtil.getAnoAtual()){
			addMensagemErroAjax("Ano: informe um valor menor ou igual ao ano atual.", null);
			return;
		}
		
		if(ano <  QuantitativoHelper.MENOR_ANO_LIMITE) {
			addMensagemErroAjax("Ano: informe um valor maior ou igual a " + QuantitativoHelper.MENOR_ANO_LIMITE + ".", null);
			obj = new QuantitativoDocente();
			ultimosQuantitativos = new ArrayList<QuantitativoDocente>();
			return;
		}
		
		obj = QuantitativoHelper.getQuantitativoDocenteByAno(docente, ano); 
		
		ultimosQuantitativos = QuantitativoHelper.getHistoricoQuantitativos(docente, getProgramaAtual(), ano, 3);
		
		if(obj == null)
			obj = new QuantitativoDocente();
		
		obj.setAno(ano);
		obj.setDocente(docente);
		
		QuantitativoHelper.preencherQtOrientacoes(obj);
	}

	/**
	 * Valida os dados do quantitativo Docente
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if (obj.getNrDisciplina() < 0)
			lista.addErro("Número de Disciplinas na Graduação");
		
		if (obj.getQtCargaHorariaAnualGrad() < 0)
			lista.addErro("Carga Horária Anual na Graduação");
		
		if (obj.getQtOrientandoMestradoProf() < 0)
			lista.addErro("Número de Orientações no Mestrado Profissional");
		
		if (obj.getQtOrientandoDoutoradoProf() < 0)
			lista.addErro("Número de Orientações no Doutorado Profissional");
		
		if (obj.getQtOrientandoDoutorado() < 0)
			lista.addErro("Número de Orientações no Doutorado");
		
		if (obj.getQtOrientandoIniciacaoCientifica() < 0)
			lista.addErro("Número de Orientações na Iniciação Científica");
		
		if (obj.getQtOrientandoMestrado() < 0)
			lista.addErro("Número de Orientações no Mestrado Acadêmico");

		if (obj.getQtOrientandoProjetoFinal() < 0)
			lista.addErro("Número de Orientações na Monografia em Graduação");
		
		if (obj.getQtOrientandoTutoria() < 0)
			lista.addErro("Número de Orientações na Tutoria");
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Método que realiza o cadastro/alteração da atuação acadêmica
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String cadastrarPassoAtuacaoAcademicaDocente() throws ConfiguracaoAmbienteException, Exception{
		try {
			checkTransacao("coletaOnline.docentes.gerenciar");
			
			if(!validate())
				return null;
			
			processador.cadastrarAlterar(obj, getUsuarioLogado().getLogin());
			
			addMensagemInformacao("Os dados da Atuação Acadêmica foram salvos com sucesso.");
			
			docenteAfastamentoMBean.setDocente(docente);
			
			finalizarOperacao();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		
		return redirect(docenteAfastamentoMBean.entrarCadastroDocenteAfastamento());
	}
	
	/**
	 * Responsável por cadastrar os dados do quantitativo do Docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String atualizar() throws DAOException{
		checkTransacao("coletaOnline.docentes.gerenciar");
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getAno(), "Ano", erros);
		
		
		addMensagens(erros);
		
		if(!validate() || !erros.isEmpty())
			return null;
		
		if(ValidatorUtil.isEmpty(obj)){
			obj.setDocente(docente);
			processador.save(obj);
		}
		else
			processador.update(obj);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Quantitativo do Docente");		
		return redirect(CADASTRO_ATUACAO_ACADEMICA);
	}
	
	/**
	 * Responsável por redirecionar para a página de cadastro de dados pessoais do Docente
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String entrarAlteracaoDadosPessoais() throws DAOException{
		checkTransacao("coletaOnline.docentes.gerenciar");
		try {
			return cadastroDocenteMBean.entrarAlterarDocente(docente.getId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	
	/**
	 * Responsável por redirecionar para a página de cadastro de afastamentos do Docente
	 * 
	 * @return
	 * @throws Exception
	 */
	public String entrarPassoCadastroAfastamento() throws Exception{
		checkTransacao("coletaOnline.docentes.gerenciar");
		docenteAfastamentoMBean.setDocente(docente);
		return docenteAfastamentoMBean.entrarCadastroDocenteAfastamento();
	}
	
	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public DocenteRelacionamentoCategoria getDocenteRelCategoria() {
		return docenteRelCategoria;
	}

	public void setDocenteRelCategoria(
			DocenteRelacionamentoCategoria docenteRelCategoria) {
		this.docenteRelCategoria = docenteRelCategoria;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public List<QuantitativoDocente> getUltimosQuantitativos() {
		return ultimosQuantitativos;
	}

	public void setUltimosQuantitativos(
			List<QuantitativoDocente> ultimosQuantitativos) {
		this.ultimosQuantitativos = ultimosQuantitativos;
	}
	
}