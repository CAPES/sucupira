package br.gov.capes.sucupira.gestaoppg.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.RegiaoDao;
import br.gov.capes.corporativo.dao.UFDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Uf;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.xls.ProcessadorRelatorioSintetizadoProgramaCurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
/**
 * MBean responsável por cuidar o relatório sintetizado de programas 
 * 
 * @author Jusabe Samuel
 *
 */
@Named("relatorioSinterizadoProgramaCursoMBean")
@SessionScoped
public class RelatorioSinterizadoProgramaCursoMBean extends SucupiraMBean<Programa>{

	public final static String TRANSACAO = "gestaoppg_relatorios_relatorioSintetizadoProgramasCursos";
	public final static String FORM = "/gestaoppg/relatorios/sintetizadoProgramaCurso/formRelatorioSintetizadoProgramaCurso";
	private static final String DOWNLOAD_RELATORIO = "/gestaoppg/relatorios/sintetizadoProgramaCurso/downloadRelSintetizadoProgramaCurso";
	
	@EJB
	private ProcessadorRelatorioSintetizadoProgramaCurso processador;
	
	private Future<SucupiraTempFile> result;
	
	private SucupiraTempFile arquivo;
	
	private boolean erro; 
	
	private List<HashMap<String, Object>> programas;
	
	/** Booleanos para indicar a ativação dos filtros no relatório */
	private boolean checkIes, checkPrograma, checkConceito, checkRegiao, checkUf, checkStatusJuridico;
	private boolean checkSituacao, checkModalidade, checkNivel, checkAvaliacao, checkConhecimento;
	
	/** Variáveis usadas na consulta do relatório */
	private long idIes, idRegiao, idUf, idConhecimento;
	private long idAreaAvaliacao, idSituacao, idModalidade, idNivel;
	private String conceitoCurso;
	private String nmPrograma, statusJuridico;
	
	/** Indica a Instituição de Ensino */
	private InstituicaoEnsino instituicaoEnsino;

	/** Áreas de Avaliação e conceitos selecionados */
	private List<AreaAvaliacao> areasAvaliacaoSelecionadas;
	private List<String> conceitosSelecionados;
	
	/** Combos dos filtros*/
	private List<SelectItem> comboAreaConhecimento;
	private List<SelectItem> comboRegiao;
	
	private String formatoRel;
	
	/** Filtro de Área de Avalição */
	private AreaAvaliacao areaAvaliacao;
	
	/**
	 * Inicia o caso de uso do relatório
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		comboAreaConhecimento = toSelectItens(getDao(AreaConhecimentoDao.class).findAllProjetado(), "id", "codigoNome");
		comboRegiao = toSelectItens(getDao(RegiaoDao.class).findAllProjetado(), "id", "nmRegiao");
		
		if(getInfoUsuario().getUsuario().getCoordenadorArea() != null) {
			areaAvaliacao = getInfoUsuario().getUsuario().getCoordenadorArea().getAreaAvaliacao();
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Limpa os dados do relatório
	 */
	private void reset() {
		checkIes = false;
		checkPrograma = false;
		checkConceito = false;
		checkRegiao = false;
		checkUf = false;
		checkSituacao = false;
		checkModalidade = false;
		checkNivel = false;
		checkAvaliacao = false;
		checkConhecimento = false;
		
		instituicaoEnsino = new InstituicaoEnsino();
		nmPrograma = "";
		statusJuridico = "-";
		formatoRel = "xlsx";

		idIes = 0;
		idRegiao = 0;
		idUf = 0;
		idSituacao = 0;
		idModalidade = 0;
		idNivel = 0;
		idConhecimento = 0;
		idAreaAvaliacao = 0;
		conceitoCurso = "1";
		
		areasAvaliacaoSelecionadas = new ArrayList<AreaAvaliacao>();
		conceitosSelecionados = new ArrayList<String>();
	}

	/**
	 * Responsável por realizar a consulta e gerar o relatório
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String gerarRelatorio() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		boolean temPrograma = isExisteDadosProgramas(); 

		if (!temPrograma) {
			addMensagemAviso("Não foi possível gerar o relatório com os dados informados.");
			return null;
		}
		
		Map<String, Object> params = new HashMap<>();
		params.put("idIes", checkIes ? idIes : 0);
		params.put("nmPrograma", checkPrograma ? nmPrograma : null);
		params.put("conceitosSelecionados", checkConceito ? conceitosSelecionados : null);
		params.put("statusJuridico", checkStatusJuridico ? statusJuridico : null);
		params.put("idRegiao", checkRegiao ? idRegiao : 0);
		params.put("idUf", checkUf ? idUf : 0);
		params.put("idSituacao", checkSituacao ? idSituacao : 0);
		params.put("idModalidade", checkModalidade ? idModalidade : 0);
		params.put("idNivel", checkNivel ? idNivel : 0);
		
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) || getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO_LEGADO)) {
			if (getAreaAvaliacao()!=null) {
                AreaAvaliacao areaCoordenador = new AreaAvaliacao(getAreaAvaliacao().getId());
                areasAvaliacaoSelecionadas.add(areaCoordenador);
            }

			params.put("areasAvaliacaoSelecionadas", areasAvaliacaoSelecionadas);
		}
		else {
		params.put("areasAvaliacaoSelecionadas", checkAvaliacao ? areasAvaliacaoSelecionadas : null);
		}
		params.put("idConhecimento", checkConhecimento ? idConhecimento : 0);
		
		return gerarXLS(params);
	}

	private boolean isExisteDadosProgramas() {
		boolean temPrograma = getDao(ProgramaDao.class).countRelatorioSintetizadoPrograma( checkIes ? idIes : 0, 
				checkPrograma ? nmPrograma : null, 
				checkConceito ? conceitosSelecionados : null, 
				checkStatusJuridico ? statusJuridico : null,
				checkRegiao ? idRegiao : 0, 
				checkUf ? idUf : 0,
				checkSituacao ? idSituacao : 0, 
				checkModalidade ? idModalidade : 0,
				checkNivel ? idNivel : 0, 
				checkAvaliacao ? areasAvaliacaoSelecionadas : null, 
				checkConhecimento ? idConhecimento : 0);
		return temPrograma;
	}
	
	/**
	 * Responsável por validar os filtros do relatório
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkIes)
			ValidatorUtil.validateRequiredFiltroBusca(idIes, "Instituição de Ensino", lista);
		if(checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(nmPrograma, "Programa", lista);
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
		if(checkModalidade)
			ValidatorUtil.validateRequiredFiltroBusca(idModalidade, "Modalidade", lista);
		if(checkNivel)
			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", lista);
		if(checkStatusJuridico && (isEmpty(statusJuridico) || statusJuridico.equals("-")))
			lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Status Jurídico");
		if(checkRegiao)
			ValidatorUtil.validateRequiredFiltroBusca(idRegiao, "Região", lista);
		if(checkUf)
			ValidatorUtil.validateRequiredFiltroBusca(idUf, "UF", lista);
		if(checkConhecimento)
			ValidatorUtil.validateRequiredFiltroBusca(idConhecimento, "Área de Conhecimento", lista);
		if(checkAvaliacao)
			ValidatorUtil.validateRequiredFiltroBusca(areasAvaliacaoSelecionadas, "Área de Avaliação", lista);
		if(checkConceito)
			ValidatorUtil.validateRequiredFiltroBusca(conceitosSelecionados, "Nota do Curso", lista);
		
		if(result != null && !result.isDone()){
			lista.addErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Responsável por gerar o relatório em xls
	 * @param params 
	 * 
	 * @return
	 * @throws Exception 
	 */
	private synchronized String gerarXLS(Map<String, Object> params) throws Exception {
		
		result = processador.gerarRelatorio(params);
		
		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de resultados encontrados.");
		
		resetArquivo();
		
		return redirect(DOWNLOAD_RELATORIO);
	}
	
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;
					
		if(result != null && result.isDone()){
			
			try {
 				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				result = null;
				erro = true;
				throw new Exception(e);
			}
			
			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}
	
	private void resetArquivo() {
		if(arquivo != null){
			if(arquivo.exists()){
				arquivo.delete();
			}
		}
		arquivo = null;
	}
	
	public String realizarDownload() throws Exception{
		if(arquivo == null)
			return null;
		
		if(formatoRel.equalsIgnoreCase("xls"))
			realizarDownloadArquivo(arquivo, "xls", "Relatorio");
		
		if(formatoRel.equalsIgnoreCase("xlsx"))
			realizarDownloadArquivo(arquivo, "xlsx", "Relatorio");
		
		return null;
	}
	
	public void realizarDownloadArquivo(File arquivo, String extensao, String nomeArquivo) throws FileNotFoundException, IOException {
		getCurrentResponse().setContentType("application/"+extensao);

		try(InputStream is = new FileInputStream(arquivo)){
			OutputStream out = getCurrentResponse().getOutputStream();
        	int c = 0;
        	byte[] buf = new byte[8192];
        	while((c = is.read(buf, 0, buf.length)) > 0){
        		out.write(buf, 0, c);
        		out.flush();
        	}
        }

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nomeArquivo + "." + extensao + "\""); 

		getFacesContext().responseComplete();
		resetArquivo();

	}
	
	/**
	 * Responsável por adicionar uma área como filtro
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void adicionarArea() throws DAOException{
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(idAreaAvaliacao, "Área de Avaliação", lista);
		
		if(lista.isEmpty()){
			for(AreaAvaliacao area : areasAvaliacaoSelecionadas){
				if (area.getId() == idAreaAvaliacao){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Área de Avaliação");
					break;
				}
			}
		}
		
		if(lista.isEmpty()){
			areasAvaliacaoSelecionadas.add(getDao(AreaAvaliacaoDao.class).findProjetadoById(idAreaAvaliacao));
			checkAvaliacao = true;
			idAreaAvaliacao = 0;
		}
		
		addMensagens(lista);
	}
	
	/**
	 * Responsável por remover uma área da lista dos filtros
	 * 
	 * @param idAreaRem
	 */
	public void removerArea(long idAreaRem){
		
		for (AreaAvaliacao areaAva : areasAvaliacaoSelecionadas){
			if (areaAva.getId() == idAreaRem){
				areasAvaliacaoSelecionadas.remove(areaAva);
				break;
			}
		}
	}
	
	/**
	 * Adiciona um conceito a lista do filtro
	 */
	public void adicionarConceito(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(conceitoCurso, "Nota do Curso", lista);
		
		if(lista.isEmpty()){
			for (String c : conceitosSelecionados){
				if (c.equals(conceitoCurso)){
					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Nota do Curso");
					break;
				}
			}
		}
		
		if(lista.isEmpty()){
			conceitosSelecionados.add(conceitoCurso);
			checkConceito = true;
			conceitoCurso = "1";
		}
		
		addMensagens(lista);
	}
	
	/**
	 * Remove um conceito da lista do filtro
	 * 
	 * @param valorConceito
	 */
	public void removerConceito(String valorConceito){
		for (String c : conceitosSelecionados){
			if (c.equals(valorConceito)){
				conceitosSelecionados.remove(c);
				break;
			}
		}
	}
	
	/**
	 * Retorna o combo das UF
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public List<SelectItem> getComboUf() {
		
		List<Uf> ufs = getDao(UFDao.class).findAllProjetada(idRegiao);
		
		boolean existe = false;
		for(Uf aux : ufs){
			if(aux.getId() == idUf){
				existe = true;
				break;
			}
		}

		if(!existe)
			idUf = 0;
		
		return toSelectItens(ufs, "id", "nmUf");
	}
	
	/**
	 * Retorna o combo com os status jurídico
	 * 
	 * @return
	 */
	public List<SelectItem> getComboStatusJuridico(){
		return InstituicaoEnsino.getComboStatusJuridico();
	}
	
	public List<SelectItem> getComboRegiao(){
		return comboRegiao;
	}
	
	public Collection<SelectItem> getComboAreaConhecimento() {
		return comboAreaConhecimento;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckConceito() {
		return checkConceito;
	}

	public void setCheckConceito(boolean checkConceito) {
		this.checkConceito = checkConceito;
	}

	public boolean isCheckRegiao() {
		return checkRegiao;
	}

	public void setCheckRegiao(boolean checkRegiao) {
		this.checkRegiao = checkRegiao;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckAvaliacao() {
		return checkAvaliacao;
	}

	public void setCheckAvaliacao(boolean checkAvaliacao) {
		this.checkAvaliacao = checkAvaliacao;
	}

	public boolean isCheckConhecimento() {
		return checkConhecimento;
	}

	public void setCheckConhecimento(boolean checkConhecimento) {
		this.checkConhecimento = checkConhecimento;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public long getIdRegiao() {
		return idRegiao;
	}

	public void setIdRegiao(long idRegiao) {
		this.idRegiao = idRegiao;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public long getIdConhecimento() {
		return idConhecimento;
	}

	public void setIdConhecimento(long idConhecimento) {
		this.idConhecimento = idConhecimento;
	}

	public List<AreaAvaliacao> getAreasAvaliacaoSelecionadas() {
		return areasAvaliacaoSelecionadas;
	}

	public void setAreasAvaliacaoSelecionadas(
			List<AreaAvaliacao> areasAvaliacaoSelecionadas) {
		this.areasAvaliacaoSelecionadas = areasAvaliacaoSelecionadas;
	}

	public List<String> getConceitosSelecionados() {
		return conceitosSelecionados;
	}

	public void setConceitosSelecionados(List<String> conceitosSelecionados) {
		this.conceitosSelecionados = conceitosSelecionados;
	}

	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public String getConceitoCurso() {
		return conceitoCurso;
	}

	public void setConceitoCurso(String conceitoCurso) {
		this.conceitoCurso = conceitoCurso;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public boolean isCheckUf() {
		return checkUf;
	}

	public void setCheckUf(boolean checkUf) {
		this.checkUf = checkUf;
	}

	public long getIdUf() {
		return idUf;
	}

	public void setIdUf(long idUf) {
		this.idUf = idUf;
	}

	public String getNmPrograma() {
		return nmPrograma;
	}

	public void setNmPrograma(String nmPrograma) {
		this.nmPrograma = nmPrograma;
	}

	public boolean isCheckStatusJuridico() {
		return checkStatusJuridico;
	}

	public void setCheckStatusJuridico(boolean checkStatusJuridico) {
		this.checkStatusJuridico = checkStatusJuridico;
	}

	public String getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public String getFormatoRel() {
		return formatoRel;
	}

	public void setFormatoRel(String formatoRel) {
		this.formatoRel = formatoRel;
	}
	
	public boolean isDisabledTipo() {
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) || getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO_LEGADO);
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	
	
}
