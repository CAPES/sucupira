package br.gov.capes.sucupirabase.jsf;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.jsf.AbstractCadastroMBean;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.comum.factory_negocio.facade.FacadeFabricaNegocio;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioEventoAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioModalidadeProgramaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorCalendarioVigente;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.DadosAcesso;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 * @param <T>
 */
public abstract class SucupiraMBean<T> extends AbstractCadastroMBean<T>{
	
	public static final int MENOR_ANO_BASE_COLETA = 2012;
	
	private static final String CAMINHO_TEMPLATE_BASE_VIEW = "/layout/base_view.xhtml";
	
	private static final String CAMINHO_TEMPLATE_BASE_RELATORIO = "/layout/base_relatorio.xhtml";
	
	private CalendarioEventoAdapter calendario;
	
	public List<SelectItem> getComboAnoBaseColeta() {
		List<SelectItem> comboAno = new ArrayList<SelectItem>();
		
		int anoAtual = CalendarUtil.getAnoAtual();
		
		while(anoAtual >= MENOR_ANO_BASE_COLETA)
			comboAno.add(new SelectItem(anoAtual, (anoAtual--)+""));
		
		return comboAno;
	}
	
	public String getTemplateBase(){
		if(getParameterBoolean("relatorio")){
			return CAMINHO_TEMPLATE_BASE_RELATORIO;
		}
		else{
			return paginaTemplate();
		}
	}
	
	protected String paginaTemplate(){
		return CAMINHO_TEMPLATE_BASE_VIEW;
	}
	
	protected IProcessadorCalendarioVigente getProcessadorCalendarioVigente(){
		return FacadeFabricaNegocio.getFabricaGestao().getProcessadorCalendarioVigente();
	}
	
	/**
	 * Responsável por recuperar o calendário de proposta acadêmica vigente.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public CalendarioModalidadeProgramaAdapter getCalendarioAcademicoVigenteProposta() throws DAOException{
		return getProcessadorCalendarioVigente().getCalendarioAcademicoVigenteProposta();
	}
	
	/**
	 * Responsável por recuperar o calendário de proposta profissional vigente.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public CalendarioModalidadeProgramaAdapter getCalendarioProfissionalVigenteProposta() throws DAOException{
		return getProcessadorCalendarioVigente().getCalendarioProfissionalVigenteProposta();
	}
	
	public String setModuloAtual(long idModulo){
		Modulo moduloAtual = Modulo.getModulo(idModulo);

		if(moduloAtual != null){
			getCurrentSession().setAttribute("moduloAtual", moduloAtual);
			return moduloAtual.getPagina();
		}

		throw new ConfiguracaoAmbienteException("Não existe nenhum módulo com o identificador igual a "+idModulo);
	}

	public long getModuloAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		if(moduloAtual != null){
			return moduloAtual.getId();
		}

		return 0;
	}
	
	public Modulo getModuloObjAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		return moduloAtual;
	}

	public String getPaginaModuloAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		if(moduloAtual != null){
			return moduloAtual.getPagina();
		}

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
	}
	
	public void redirectNovoPortalSucupira(String page) throws IOException {
		String url = ParametroHelper.getInstance().getParametro(ParametrosGerais.URL_NOVO_PORTAL_SUCUPIRA);
		FacesContext.getCurrentInstance().getExternalContext().redirect(url + page);
	}
	
	public boolean isUsuarioDAV(){
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.DIRETOR_AVALIACAO, Grupo.GESTOR_DAV_CGAA, Grupo.GESTOR_DAV_CGI, Grupo.GESTOR_DAV_CGPA, Grupo.TECNICO_DAV_CAA,  Grupo.TECNICO_DAV_CGI,  Grupo.TECNICO_DAV_CGPA);
	}

	public boolean isGestorDAV() {
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.GESTOR_DAV_CGI);
	}
	
	public boolean isModuloGestaoPPG(){
		return getModuloAtual() == Modulo.GESTAO_PPG;
	}
	
	public boolean isModuloCoordenadorPrograma(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_PPG;
	}
	
	public boolean isModuloCoordenadorProgramaOrProReitor(){
		return isModuloCoordenadorPrograma() || isModuloProReitor();
	}
	
	public boolean isModuloProReitor(){
		return getModuloAtual() == Modulo.PORTAL_PRO_REITOR;
	}
	
	public boolean isModuloColetaOnline(){
		return getModuloAtual() == Modulo.COLETA_ONLINE;
	}
	
	public boolean isPortalGestorCapes(){
		return getModuloAtual() == Modulo.PORTAL_GESTOR_CAPES;
	}
	
	public boolean isModuloGestaoCursosNovos(){
		return getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS;
	}
	
	public boolean isModuloGestaoMinterDinter(){
		return getModuloAtual() == Modulo.GESTAO_MINTER_DINTER;
	}
	
	public boolean isModuloConsultor(){
		return getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}
	
	public boolean isModuloCoordenadorArea(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean isModuloAvaliacaoPrograma(){
		return getModuloAtual() == Modulo.AVALIACAO_PROGRAMAS;
	}
	
	public boolean isModuloAgenciaFomento(){
		return getModuloAtual() == Modulo.PORTAL_COORDENADOR_AGENCIA_FOMENTO;
	}
	
	public boolean isModuloCTC(){
		return getModuloAtual() == Modulo.PORTAL_CTC;
	}
	
	public InfoUsuarioBean getInfoUsuario(){
		return BeanUtil.getBean(InfoUsuarioBean.class);
	}

	public UsuarioSucupira getUsuarioLogado(){
		return getInfoUsuario().getUsuario();
	}
	
	public UsuarioSucupira getUsuarioPublico(){
		return getInfoUsuario().getUsuarioPublico();
	}
	
	public boolean existeUsuarioPublicoLogado(){
		return getInfoUsuario().existeUsuarioPublicoLogado();
	}
	
	public boolean isUsuarioLogadoComo(){
		return getInfoUsuario().isUsuarioLogadoComo();
	}
	
	/**
	 * Método responsável por cancelar uma operação
	 * 
	 * @return
	 */
	public String cancelar(){

		finalizarOperacao();

		if(getModuloObjAtual() != null)
			return getModuloObjAtual().getPagina();

		return null;
	}
	
	public void checkTransacao(String operacao) throws SegurancaException{
		SegurancaUtil.checkTransaction(operacao, getUsuarioLogado());
	}

	public void checkTransacao(String... operacoes) throws SegurancaException{
		SegurancaUtil.checkTransaction(getUsuarioLogado(), operacoes);
	}
	
	public boolean isUsuarioAutorizado(String... operacoes){
		for(String o : operacoes){
			if(SegurancaUtil.isAutorizado(o, getUsuarioLogado())){
				return true;
			}
		}
		return false;
	}

	public DadosAcesso getDadosAcesso(){
		return (DadosAcesso) getCurrentSession().getAttribute("acesso");
	}
	
	/**
	 * Informa se os serviços e frontend do projeto Sucupira 2.0 estão ativos para utilização.
	 * @return
	 */
	public boolean isAcessoNovoPortalHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_NOVO_PORTAL_SUCUPIRA);
	}
	
	public boolean isAcessoDestaqueDocenteHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_DESTAQUE_DOCENTE);
	}
	
	public boolean isAcessoDestaqueEgressoHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_DESTAQUE_EGRESSO);
	}
	
	public boolean isAcessoDestaqueProducaoClassificacaoHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_DESTAQUE_PRODUCAO_CLASSIFICACAO);
	}
	
	public boolean isAcessoDestaqueTccProducaoHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_DESTAQUE_TCC_PRODUCAO);
	}
	
	public boolean isAcessoDestaqueCicloAvaliativoHabilitado() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_DESTAQUE_CICLO_AVALIATIVO);
	}

}