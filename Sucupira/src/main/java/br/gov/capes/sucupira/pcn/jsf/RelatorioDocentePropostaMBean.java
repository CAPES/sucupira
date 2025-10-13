package br.gov.capes.sucupira.pcn.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorGeracaoRelatorioPropostas;
import br.gov.capes.sucupira.pcn.relatorio.RelatorioPropostaProgramaXLS;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean responsável pela geração do relatório Docente de proposta
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class RelatorioDocentePropostaMBean extends SucupiraMBean<PropostaPrograma>
implements ConsultadorProposta {

	private static final String TRANSACAO = "cursosNovos_relatorioIndicadoresPropostas_gerarRelatorio";

	private static final String CONSULTA = "/cursos_novos/relatorios/docenteProposta/consultaIndicadoresDocenteProposta";

	private final static String REL = "/cursos_novos/relatorios/docenteProposta/gerarRelatorio";

	/** Responsável pela consulta geral referente as propostas de cursos novos */
	@Inject
	private ConsultadorPropostaMBean consultador;

	/** Responsável pelas validações de regra de negócio referente a geração de relatório */
	@EJB
	private ProcessadorGeracaoRelatorioPropostas processadorRelatorio;

	/** Indica o tipo de relatório a ser gerado */
	private List<String> relatoriosSelecionados;

	private List<Integer> relatorios; 

	private Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;

	/** Indica uma mensagem de erro referente ao relatório */
	private String msgErro;

	/**
	 * Construtor padrão
	 */
	public RelatorioDocentePropostaMBean() {
		reset();
	}

	/**
	 * Responsável por inicializer os objetos
	 */
	private void reset() {
		obj = new PropostaPrograma();
		relatoriosSelecionados = new ArrayList<>();
		relatorios = new ArrayList<>();
		result = null;
		arquivo = null;
		msgErro = null;
	}

	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);

		consultador.reset();
		consultador.setConsultador(this);
		consultador.setPaginacao(new PaginacaoListagem(1));

		return redirect(CONSULTA);
	}

	/**
	 * Responsável por realizar a consulta das propostas do coordenador de área
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultarPropostas() throws Exception{
		consultador.consultar();

		return redirect(CONSULTA);
	}

	@Override
	public void recuperarDadosProposta() throws DAOException {
		// TODO Auto-generated method stub

	}

	@Override
	public String finalizarConsulta() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * Responsável por selecionar uma determinada proposta
	 * 
	 * @param proposta
	 */
	public void propostaSelecionada(PropostaPrograma proposta){
		reset();
		obj = proposta;

	}

	/**
	 * Método responsável por verificar os campos obrigatórios referentes a geração de relatório
	 * 
	 * @return
	 */
	private boolean validar(){
		ListaMensagens lista = new ListaMensagens();

		if(result != null && !result.isDone()){
			lista.addErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		}

		if (!relatorios.isEmpty()) {
			for(long tp : relatorios) {
				if (!RelatorioPropostaProgramaXLS.getTiposRelatorioXLS().containsKey(tp))
					lista.addErro("O tipo de relatório selecionado não pode ser gerado.");
			}
		} else
			lista.addErro("É necessário escolher um tipo de relatório para que o mesmo possa ser gerado.");

		if (lista.isEmpty())
			return true;
		else{
			addMensagens(lista);
			return false;
		}

	}

	/**
	 * Método responsável pela geração do relatório
	 * 
	 * @return
	 * @throws IOException 
	 * @throws NegocioException 
	 * @throws DAOException 
	 */
	public String gerarRelatorio() throws DAOException, NegocioException, IOException {

		for(String rs : relatoriosSelecionados) {
			relatorios.add(Integer.valueOf(rs));			
		}

		checkTransacao(TRANSACAO);
		if (!validar())
			return null;

		arquivo = null;

		result = processadorRelatorio.gerarRelatorioXLS(obj, relatorios);

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de dados a serem geradas.");

		return redirect(REL);
	}

	/**
	 * Método responsável em realizar o download do arquivo referente ao relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		if (arquivo != null) {
			getCurrentResponse().setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8");

			OutputStream out = getCurrentResponse().getOutputStream();

			byte[] buf = new byte[8192];

			try(InputStream is = new FileInputStream(arquivo)) {

				int c = 0;

				while ((c = is.read(buf, 0, buf.length)) > 0) {
					out.write(buf, 0, c);
					out.flush();
				}
			}

			String nome = "Relatório_proposta";

			if (obj != null)
				nome += "_"+ obj.getNumero()+"_"+obj.getAno();

			getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".xls\""); 

			getFacesContext().responseComplete();

		} else {
			addMensagemErro(msgErro);
		}
		return null;
	}

	/**
	 * Método responsável em indicar a finalização da geração de relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;

		if(result != null && result.isDone()){
			try {
				arquivo =  result.get();
			} catch (InterruptedException | ExecutionException e) {
				if (e.getCause() != null && e.getCause() instanceof NegocioException)
					msgErro = e.getCause().getMessage();
				else
					throw new Exception(e);
				return true;
			}
			result = null;
			return true;
		}else{
			return false;
		}
	}

	/**
	 * Método responsável em retornar os tipos de relatórios
	 * 
	 * @return
	 */
	public Collection<SelectItem> getTiposRelatorio(){
		Map<Long,String> tipos = RelatorioPropostaProgramaXLS.getTiposRelatorioXLS();
		List<SelectItem> select = new ArrayList<SelectItem>();

		for (Entry<Long,String> t : tipos.entrySet()){
			SelectItem item = new SelectItem();
			item.setLabel(t.getValue());
			item.setValue(t.getKey());

			select.add(item);
		}

		return select;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public String getMsgErro() {
		return msgErro;
	}

	public void setMsgErro(String msgErro) {
		this.msgErro = msgErro;
	}

	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public List<String> getRelatoriosSelecionados() {
		return relatoriosSelecionados;
	}

	public void setRelatoriosSelecionados(List<String> relatoriosSelecionados) {
		this.relatoriosSelecionados = relatoriosSelecionados;
	}

	public List<Integer> getRelatorios() {
		return relatorios;
	}

	public void setRelatorios(List<Integer> relatorios) {
		this.relatorios = relatorios;
	}


}
