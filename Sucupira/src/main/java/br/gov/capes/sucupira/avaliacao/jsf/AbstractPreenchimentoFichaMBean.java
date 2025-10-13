package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;

import javax.inject.Inject;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.seguranca.dominio.Usuario;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.modelo.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Abstract responsável pelas ações do preenchimento de ficha
 * 
 * @author Thalisson Muriel
 *
 */
public class AbstractPreenchimentoFichaMBean extends SucupiraMBean<AbstractFichaAvaliacao>{
	
	protected final static String VISUALIZAR_FICHA = "/avaliacao/preenchimentoFichaAvaliacao/viewPreenchimentoFicha";
	
	protected final static String VISUALIZAR_PUBLICO = "/public/avaliacao/preenchimentoFichaAvaliacao/viewPreenchimentoFicha";
	
	protected final static String INDEX_PUBLICO = "/public/proposta/index_solicitacoes";
	
	protected final static String LISTAGEM = "/avaliacao/preenchimentoFichaAvaliacao/listaPreenchimentoFicha";
	
	protected final static String RESULTADO_MINTER_DINTER = "/gestao_minter_dinter/listaResultados";
	
	@Inject
	protected FichaAvaliacaoHelper helper;
	
	private DocumentoAvaliacaoArea relatorioArea;
	private DocumentoAvaliacaoArea relatorioAreaReconsideracao;
	
	
	/**
	 * Responsável por recuperar os dados da ficha de avaliação, independente do seu tipo, 
	 * de acordo com a área de avaliação em questão
	 * 
	 * @param abstractFicha
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ServicoDocumentosException 
	 * @throws DAOException 
	 */
	protected void carregaDadosFichaAreaAvaliacao(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException{
		obj = helper.carregaDadosFichaAreaAvaliacao(abstractFicha);
	}
	
	/**
	 * Responsável por carregar os dados complementares da ficha de avaliação. 
	 * Quesitos, quesitos de excelência, complementos, historico de preenchimento e pedido de reconsideração
	 * 
	 * @param publico
	 * @throws DAOException
	 * @throws IOException
	 */
	protected void carregarDadosComplementares(boolean publico) throws DAOException, IOException {
		helper.carregarDadosComplementares(obj.getPreenchimentoFicha(), publico || (getModuloObjAtual().isPortalProReitor() || getModuloObjAtual().isPortalCoordenadorPpg()));
	}
	
	/**
	 * Responsável por visualizar os dados preenchidos na ficha de avaliação
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	protected String visualizar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		carregarDadosComplementares(false);
		
		setRelatorioArea(abstractFicha);

		return redirect(VISUALIZAR_FICHA);
	}

	protected String visualizarPublico(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		carregarDadosComplementares(true);

		return redirect(VISUALIZAR_PUBLICO);
	}
	
	public FichaAvaliacaoProposta getFichaProposta(){
		return (FichaAvaliacaoProposta)obj;
	}
	
	public FichaAvaliacaoPrograma getFichaPrograma(){
		return (FichaAvaliacaoPrograma)obj;
	}
	
	public FichaAvaliacaoMinterDinter getFichaMinterDinter(){
		return (FichaAvaliacaoMinterDinter)obj;
	}
	
	/**
	 * Indica que é uma avaliação de cursos novos
	 * 
	 * @return
	 */
	public boolean isAvaliacaoCursosNovos(){
		return obj.getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS;
	}
	
	/**
	 * Indica que é uma avaliação de cursos novos ou minter dinter
	 * @return
	 */
	public boolean isAvaliacaoCursosNovosOuMinterDinter(){
		return isAvaliacaoCursosNovos() || isAvaliacaoMinterDinter();
	}
	
	/**
	 * Indica que é uma avaliação de programa
	 * 
	 * @return
	 */
	public boolean isAvaliacaoPrograma(){
		return obj.getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS;
	}
	
	/**
	 * Indica que é uma avaliação de minter/dinter
	 * 
	 * @return
	 */
	public boolean isAvaliacaoMinterDinter(){
		return obj.getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
	}
	
	@Override
	public boolean isAlterar(){
		if(obj instanceof FichaAvaliacaoProposta)
			return getFichaProposta().getId() > 0;
		else if(obj instanceof FichaAvaliacaoPrograma)
			return getFichaPrograma().getId() > 0;
		else if(obj instanceof FichaAvaliacaoMinterDinter)
			return getFichaMinterDinter().getId() > 0;
		else
			return false;
	}
	
	/**
	 * Responsável pela area de avaliação
	 * 
	 * @return
	 */
	protected AreaAvaliacao getAreaAvaliacao(){
		if(obj instanceof FichaAvaliacaoProposta)
			return getFichaProposta().getProposta().getAreaAvaliacao();
		else if(obj instanceof FichaAvaliacaoPrograma)
			return getFichaPrograma().getPrograma().getAreaConhecimento().getAreaAvaliacao();
		else if(obj instanceof FichaAvaliacaoMinterDinter)
			return getFichaMinterDinter().getProposta().getAreaAvaliacao();
		else
			return null;
	}

	public long getEventoComplementos(){
		if (isAvaliacaoCursosNovos())
			return Evento.ANALISE_MERITO_PCN;
		else if (isAvaliacaoMinterDinter())
			return Evento.ANALISE_MERITO_MINTER_DINTER;
		else if (isAvaliacaoPrograma())
			return Evento.ANALISE_MERITO_PROGRAMA;
		else
			return 0;
	}
		
	public boolean isExibiDesmembramentoCurso(){
		return helper.isExibiDesmembramentoCurso(obj);
	}
	
	public boolean isExibiDesmembramentoCursoCTC(){
		return helper.isExibiDesmembramentoCursoCTC(obj);
	}
	
	public boolean isExibiDesmembramentoCursoReconsideracao(){
		return helper.isExibiDesmembramentoCursoReconsideracao(obj);
	}
	
	public boolean isExibiDesmembramentoCursoReconsideracaoCTC(){
		return helper.isExibiDesmembramentoCursoReconsideracaoCTC(obj);
	}
	
	public boolean isExecutaSalvamentoAutomatico(){
		return helper.isExecutaSalvamentoAutomatico();
	}
	
	public int getIntervaloSalvamentoAutomatico(){
		return helper.getIntervaloSalvamentoAutomatico();
	}
	
	protected String getUsuarioRequisicao(boolean publico){
		
		String identificador = "", nome = "", logadoComo = "";
		if (publico && ValidatorUtil.isNotEmpty(getUsuarioPublico())){
			IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(getUsuarioPublico().getId(), TipoIdentificadorRegistrado.CPF.getId());
			if (ValidatorUtil.isNotEmpty(ir))
				identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
			else
				identificador = "(CPF NÃO ENCONTRADO)";
			nome = "USUÁRIO PÚBLICO"; 
		} else if (ValidatorUtil.isNotEmpty(getModuloObjAtual()) && ValidatorUtil.isNotEmpty(getUsuarioLogado())){
			
			Usuario pessoaLogada = new Usuario();
			if (ValidatorUtil.isNotEmpty(getUsuarioLogado().getUsuarioLogado())){
				pessoaLogada = getUsuarioLogado().getUsuarioLogado();
				logadoComo = " - LOGADO COMO: "+getUsuarioLogado().getNome();
			} else {
				pessoaLogada = getUsuarioLogado();
			}
			
			IdentificadorRegistrado ir = getDao(IdentificadorRegistradoDao.class).findByPessoaTipoIdentificador(pessoaLogada.getId(), TipoIdentificadorRegistrado.CPF.getId());
			if (ValidatorUtil.isNotEmpty(ir))
				identificador = "("+ir.getNumeroIdentificadorRegistrado().substring(0, 3)+".XXX.XXX-XX)";
			else
				identificador = "(CPF NÃO ENCONTRADO)";
			nome = "GERADO POR: " + pessoaLogada.getNome().toUpperCase(); 
		}
		
		return nome + " " + identificador + " " + logadoComo;
	}
	
	public boolean isHabilitaNotaCTC() throws DAOException {
		return isAvaliacaoCursosNovos() && ParametroAvaliacaoHelper.getInstance().getParametroBoolean(ParametrosGeraisAvaliacao.HABILITAR_NOTA_CTC);
	}
	
	private void setRelatorioArea(AbstractFichaAvaliacao ficha) throws DAOException, ServicoDocumentosException {
		if(ficha.isAvaliacaoPrograma()) {
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, ficha.getId());
			relatorioArea = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
					ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.AVALIACAO);
			
			if(helper.mostraRelatorioAreaReconsideracao(ficha))
				relatorioAreaReconsideracao = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoAreaAvaliacao(ficha.getPreenchimentoFicha().getFichaAvaliacao().getEtapa().getPeriodoAvaliacao().getId(), 
					ficha.getPreenchimentoFicha().getFichaAreaAvaliacao().getArea().getId(), TipoEtapa.RECONSIDERACAO);
			
			if (relatorioArea != null)
				relatorioArea.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioArea.getIdDocumento()));
			
			if (relatorioAreaReconsideracao != null)
				relatorioAreaReconsideracao.setArquivo(BeanUtil.getBean(ArquivoMBean.class).getArquivo(relatorioAreaReconsideracao.getIdDocumento()));
		}
	}

	public DocumentoAvaliacaoArea getRelatorioArea() {
		return relatorioArea;
	}

	public void setRelatorioArea(DocumentoAvaliacaoArea relatorioArea) {
		this.relatorioArea = relatorioArea;
	}

	public DocumentoAvaliacaoArea getRelatorioAreaReconsideracao() {
		return relatorioAreaReconsideracao;
	}

	public void setRelatorioAreaReconsideracao(DocumentoAvaliacaoArea relatorioAreaReconsideracao) {
		this.relatorioAreaReconsideracao = relatorioAreaReconsideracao;
	}
}