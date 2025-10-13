package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ClientelaDetalhePeriodo;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por realizar as operações que envolvem o relatório de envio pendente do coleta
 * 
 * @author Anelisa Diógenes 
 */

@Named("relEnvioPendenteColetaMBean")
@SessionScoped
public class RelEnvioPendenteColetaMBean extends SucupiraMBean<RelEnvioPendenteColetaMBean>{
	
	/** Transação para acesso ao caso de uso */
	public final static String TRANSACAO = "coletaOnline_envioPendenteColeta_visualizar";
	
	/** Caminho para o form da geração do relatório */
	public final static String FORM = "/coleta_online/relEnvioPendenteColeta/formRelEnvioPendenteColeta";
	
	/** Caminho para o relatório */
	public final static String RELATORIO = "/coleta_online/relEnvioPendenteColeta/relEnvioPendenteColeta";
	
	/** Variáveis usadas no filtro da consulta */
	private boolean checkInstituicao, checkClientela, checkCalendario;
	
	/** Indica a ies utilizado na consulta */
	private InstituicaoEnsino instituicaoEnsino;
	
	/** Indica o calendário utilizado na consulta */
	private CalendarioEvento calendario;
	
	/** Indica os programas associados a uma ies selecionada no combobox */
	private List<SelectItem> programas;
	
	/** Indica a clientela detalhe utilizado na consulta */
	private ClientelaDetalhePeriodo clientelaDetalhe;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/**Indica o resultado da consulta para a geração do relatório */
	private Map<ClientelaDetalhePeriodo, Map<InstituicaoEnsino, ArrayList<Programa>>> resultado;
	
	/**
	 * Inicializa os objetos da geração do relatório
	 */
	public void reset(){
		checkInstituicao = false;
		checkClientela = false;
		checkCalendario = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		clientelaDetalhe = new ClientelaDetalhePeriodo();
		calendario = new CalendarioEvento();
		
		resultado = new LinkedHashMap<>();
		
		tipoExibicaoRelatorio = "html";
	}
	
	/**
	 * Método que inicia o caso de uso
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(FORM);
	}
	
	/**
	 * Método responsável por gerar o relatório
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException 
	 */
	public String gerarRelatorio() throws DAOException, IOException{
		checkTransacao(TRANSACAO);
		
		if(!valitate())
			return null;
		
		long idClientelaDetalhe = 0;
		long idInstConsulta = 0;
		long idCalendario = 0;
		resultado = new LinkedHashMap<>();
		
		idCalendario = calendario.getId();
		
		calendario = getGenericDao().findByPrimaryKey(CalendarioEvento.class, calendario.getId());
		
		if(checkClientela)
			idClientelaDetalhe = clientelaDetalhe.getId();
		
		if(checkInstituicao)
			idInstConsulta = instituicaoEnsino.getId();
		
		resultado = getDao(ProgramaDao.class).gerarRelatorioEnvioPendencia(idCalendario, idClientelaDetalhe, idInstConsulta);
		
		if(ValidatorUtil.isEmpty(resultado)){
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return RELATORIO;
	}
	
	/**
	 * Responsável por gerar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Calendário", "Clientela", "Instituição de Ensino", "Programa", "Coordenador(a)", "Modalidade"});
		
		for(ClientelaDetalhePeriodo clientela : resultado.keySet()){
			for(InstituicaoEnsino ies : resultado.get(clientela).keySet()){
				for(Programa p : resultado.get(clientela).get(ies)){
					
					linhas.add(new String[]{
							calendario.getDenominacao(),
							clientela.getDenominacao(),
							ies.getNmPessoa(),
							p.getDescricao(),
							(p.getCoordenadorPrograma().getPessoa().getNmPessoa() != null ? p.getCoordenadorPrograma().getPessoa().getNmPessoa() : "-"),
							p.getModalidade().getNome()
					});
				}
			}
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Método responsável por realizar as validações dos filtros para a geração do relatório
	 * 
	 * @return
	 */
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkClientela)
			ValidatorUtil.validateRequiredFiltroBusca(clientelaDetalhe, "Clientela", lista);
		
		if(checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);
		
		ValidatorUtil.validateRequired(calendario, "Calendário", lista);

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método que retorna a listagem das clientelas ativas pelo calendário
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getClientelasByCalendario() throws Exception{
		return toSelectItens(getDao(ClientelaDetalhePeriodoDao.class).findByCalendario(calendario.getId()), "id", "denominacao");
	}
	
	/**
	 * Método que retorna uma listagem de Instituições de Ensino associadas a uma clientela
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getIesClientela() throws Exception{
		return toSelectItens(getDao(ClientelaDetalhePeriodoDao.class).findIesByClientelaDetalhePeriodo(clientelaDetalhe.getId()), "id", "nmPessoa");
	}
		
	/**
	 * Método responsável por retornar uma listagem dos calendários do evento coleta
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendarioColeta() throws Exception{
		if(!(calendario.getId()>0)){
			checkClientela = false;
			checkInstituicao = false;
		}
		return toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeral(), "id", "denominacao");
	}
	
	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isCheckClientela() {
		return checkClientela;
	}

	public void setCheckClientela(boolean checkClientela) {
		if(!checkClientela){
			checkInstituicao = false;
			instituicaoEnsino = new InstituicaoEnsino();
		}
		this.checkClientela = checkClientela;
	}

	public ClientelaDetalhePeriodo getClientelaDetalhe() {
		return clientelaDetalhe;
	}

	public void setClientelaDetalhe(ClientelaDetalhePeriodo clientelaDetalhe) {
		this.clientelaDetalhe = clientelaDetalhe;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public Map<ClientelaDetalhePeriodo, Map<InstituicaoEnsino, ArrayList<Programa>>> getResultado() {
		return resultado;
	}

	public void setResultado(Map<ClientelaDetalhePeriodo, Map<InstituicaoEnsino, ArrayList<Programa>>> resultado) {
		this.resultado = resultado;
	}

}
