package br.gov.capes.sucupira.pcn.jsf;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.VisibilidadeTipoSituacaoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.VisibilidadeTipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorGeracaoRelatorioPropostas;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

@Named
@ViewScoped
public class VisualizacaoPropostaCursoNovoMBean extends SucupiraMBean<PropostaPrograma> {

	private static final String VISUALIZAR = "/cursos_novos/view/viewPropostaPopup";

	private static final String RELATORIO = "/cursos_novos/view/gerarRelatorio";

	@Inject
	private PropostaProgramaHelper propostaHelper;

	/** Responsável pela construção e geração do relatório de proposta de curso novo */
	@EJB
	private ProcessadorGeracaoRelatorioPropostas gerador;

	/** Representa uma lista de arquivos */
	private Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;

	private boolean erroRelatorio;

	private Map<TipoSituacaoProposta,VisibilidadeTipoSituacaoProposta> visibilidades;

	private List<PropostaConteudoMetadado> conteudo;

	private boolean exibirProcessoRelatorio;

	public void visualizar() throws DAOException{
		Long idProposta = getParameterLong("proposta");

		getGenericDao().checkExitencia(PropostaPrograma.class, idProposta);

		obj = propostaHelper.recuperarDadosProposta(idProposta);
		visibilidades = getDao(VisibilidadeTipoSituacaoPropostaDao.class).findByCalendario(obj.getCalendario().getId());
	}

	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @param proposta
	 * @param publica
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception
	 */
	public void gerarRelatorio() throws DAOException, NegocioException {

		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return;
		}

		Long idProposta = getParameterLong("proposta");

		getGenericDao().checkExitencia(PropostaPrograma.class, idProposta);
		PropostaPrograma proposta = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta);

		arquivo = null;
		erroRelatorio = false;
		exibirProcessoRelatorio = true;

		result = gerador.gerarRelatorio(proposta);

	}

	/**
	 * Indica a realização do relatório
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
			} catch (Exception e) {
				erroRelatorio = true;
				result = null;
				throw new Exception(e);
			}

			erroRelatorio = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}

	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[819200];

		try(InputStream is = new FileInputStream(arquivo)) {

			int c = 0;

			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
		}

		String nome = "proposta";

		if (obj != null)
			nome = nome +"_"+ obj.getNumero()+"_"+obj.getAno();

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Responsável por exibir o histórico relacionado as propostas
	 * 
	 * @return
	 */
	public boolean exibirHistorico(){
		return (getUsuarioLogado() != null && (getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) || (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) || getModuloAtual() == Modulo.PORTAL_CONSULTOR));
	}

	public boolean exibirSituacao(TipoSituacaoProposta tipo){
		if (exibirHistorico())
			return true;
		else {
			return visibilidades.get(tipo).isVisivel();
		}
	}

	public boolean exibirDescricaoSituacao(TipoSituacaoProposta tipo){
		if (exibirHistorico()){
			return true;
		}else if (exibirSituacao(tipo)){
			return visibilidades.get(tipo).isDescricaoVisivel();
		}
		return false;
	}

	public boolean inibirNome(TipoSituacaoProposta tipo){
		return ValidatorUtil.isNotEmpty(getUsuarioPublico()) && getUsuarioPublico().isAcessoPublico() 
				&& ValidatorUtil.isNotEmpty(tipo) && tipo.isAnalisadaCtc();
	}

	public void visualizarMetadados(MetadadosPrograma metadado){
		conteudo = obj.getMapaMetadados().get(metadado);
	}

	public List<PropostaConteudoMetadado> getConteudo() {
		return conteudo;
	}

	public List<MetadadosPrograma> getMetadados(){
		return new ArrayList<MetadadosPrograma>(obj.getMapaMetadados().keySet());
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public boolean isExibirProcessoRelatorio() {
		return exibirProcessoRelatorio;
	}

	public void setExibirProcessoRelatorio(boolean exibirProcessoRelatorio) {
		this.exibirProcessoRelatorio = exibirProcessoRelatorio;
	}

}
