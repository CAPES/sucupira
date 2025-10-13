package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.dto.EtapaAvaliacaoDto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorConcluirProjetoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * 
 * MBean responsável pela conclusão de um projeto minter/dinter
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class ConcluirProjetoMinterDinterMBean  extends SucupiraMBean<PropostaMinterDinter> {

	private static final String TRANSACAO_RECONSIDERACAO_MD = "minterDinter_concluirProjetoReconsideracao_gerenciar";
	
	private static final String TRANSACAO_MD = "minterDinter_concluirProjeto_gerenciar";
	
	private static final String LISTAGEM_MD = "/gestao_minter_dinter/concluirProposta/listaProjetosConclusao";
	
	private boolean checkNumeroAno, checkIesPromotora, checkIesReceptora, checkPrograma, checkArea, checkSituacao, checkTipo, checkEtapa;
	
	/** Numero do Projeto */
	private Long numero = null;
	
	/** Ano do Projeto */
	private Long ano = null;
	
	/** Instituição Promotora do Projeto */
	private InstituicaoEnsino iesPromotora;
	
	/** Instituição Receptora do Projeto */
	private InstituicaoEnsino iesReceptora;
	
	/** Programa Promotor do Projeto */
	private String programa;
	
	/** Área de Avaliação do Projeto */
	private AreaAvaliacao area;
	
	private EtapaAvaliacaoDto etapa;
	
	/** Situação do Projeto */
	private TipoSituacaoProjeto situacao;
	
	/** Tipo do Projeto */
	private TipoMinterDinter tipo;
	
	/** Indica se é de reconsideração */
	private boolean reconsideracao;
	
	private boolean prazoReconsideracao;
	
	/** Projetos encontrados na consulta */
	private List<PropostaMinterDinter> projetos;
	
	/** Mapa que indica quais projetos foram selecionados */
	private Map<PropostaMinterDinter, Boolean> mapaCheckedProjeto;
	
	/** Processador responsavel pela criação dos programas minter/dinter a partir dos projetos minter/dinter */
	@Inject
	private ProcessadorConcluirProjetoMinterDinter processador;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	@EJB
	private ProcessadorPropostaMinterDinter processadorProposta;

	/** Armazena as situações dos projetos em caso de multiplas situações consultadas */
	private List<TipoSituacaoProjeto> tiposSituacoes;

	private boolean disabledSituacao;
	
	public void reset(){
		numero = null;
		ano	= null;
		iesPromotora = new InstituicaoEnsino();
		iesReceptora = new InstituicaoEnsino();
		programa = "";
		area = new AreaAvaliacao();
		etapa = new EtapaAvaliacaoDto();
		situacao = new TipoSituacaoProjeto();
		tipo = new TipoMinterDinter();
		projetos = new ArrayList<PropostaMinterDinter>();
		tipo = new TipoMinterDinter();
		mapaCheckedProjeto = new HashMap<PropostaMinterDinter, Boolean>();
		tiposSituacoes = new ArrayList<TipoSituacaoProjeto>();
		
		checkArea = false;
		checkIesPromotora = false;
		checkIesReceptora = false;
		checkNumeroAno = false;
		checkPrograma = false;
		checkSituacao = false;
		checkTipo = false;
		checkEtapa = false;
		
		disabledSituacao = false;
	}
	
	public String iniciar(boolean reconsideracao){
		
		reset();
		
		this.reconsideracao = reconsideracao;
		
		if (!reconsideracao) {
			tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO_DESC));
			tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
			tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		} else {
			tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
		}
		
		return redirect(LISTAGEM_MD);
	}
	
	public void propostasSolicitadas(ValueChangeEvent e){
		
		boolean trazerSolicitadas = (boolean) e.getNewValue();
		
		if (trazerSolicitadas){
			tiposSituacoes = new ArrayList<TipoSituacaoProjeto>();
			tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO,TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO_DESC));
			
			situacao = tiposSituacoes.get(0);
			
			checkSituacao = true;
			disabledSituacao = true;
		} else {
			
			checkSituacao = false;
			disabledSituacao = false;
			
			tiposSituacoes = new ArrayList<TipoSituacaoProjeto>();
			situacao = new TipoSituacaoProjeto();
			
			if (reconsideracao) {
				disabledSituacao = true;
				checkSituacao = true;
				
				tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_RECONSIDERACAO_DESC));
				
				situacao = tiposSituacoes.get(0);
			} else {
				
				tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO, TipoSituacaoProjeto.RESULTADO_PUBLICADO_AVALIACAO_DESC));
				tiposSituacoes.add(new TipoSituacaoProjeto(TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA, TipoSituacaoProjeto.RECUSADA_RECONSIDERACAO_PRO_REITORIA_DESC));
				
			}
		}
		
	}
	
	public String consultar() throws DAOException{
		
		Long numConsulta = null;
		Long anoConsulta = null;
		String nmPrograma = null;
		long iesPConsulta = 0;
		long iesRConsulta = 0;
		long areaConsulta = 0;
		long tipoConsulta = 0;
		List<Long> situacaoConsulta = new ArrayList<Long>();
		
		erros = new ListaMensagens();
		
		if (checkNumeroAno && ValidatorUtil.validateRequiredFiltroBusca(numero, "Número", erros) && ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", erros)){
			numConsulta = numero;
			anoConsulta = ano;
		}
		if (checkPrograma && ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros))
			nmPrograma = programa;
		if (checkIesPromotora && ValidatorUtil.validateRequiredFiltroBusca(iesPromotora, "Instituição Promotora", erros))
			iesPConsulta = iesPromotora.getId();
		if (checkIesReceptora && ValidatorUtil.validateRequiredFiltroBusca(iesReceptora, "Instituição Receptora", erros))
			iesRConsulta = iesReceptora.getId();
		if (checkArea && ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", erros))
			areaConsulta = area.getId();
		if (checkTipo && ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo do Projeto", erros))
			tipoConsulta = tipo.getId();
		if (checkSituacao && ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação do Projeto", erros))
			situacaoConsulta.add(situacao.getId());
		else
			situacaoConsulta.addAll(SucupiraUtil.getIdsObjetos(tiposSituacoes));

		if (!erros.isEmpty()) {
			addMensagens(erros);
			return null;
		}
		
		Date dataReconsideracao = null;
		if (prazoReconsideracao){
			int diasReconsideracao = processadorProposta.getParametroInt(FacadeFabricaDominio.getFabricaAvaliacao().newParametrosGeraisAvaliacao().NR_DIAS_RECONSIDERACAO_MINTER_DINTER);
			dataReconsideracao = CalendarUtil.decrementarDias(diasReconsideracao);
		}
		
		if (!reconsideracao)
			projetos = getDao(PropostaMinterDinterDao.class).findPropostasDisponivelConclusaoRecomendadas(numConsulta, anoConsulta, 
					iesPConsulta, iesRConsulta, nmPrograma, areaConsulta, situacaoConsulta, tipoConsulta, dataReconsideracao, checkEtapa ? etapa.getId() : null);
		else{
			projetos = getDao(PropostaMinterDinterDao.class).findPropostasReconsideradasDisponivelConclusao(numConsulta, anoConsulta, 
					nmPrograma, null, iesPConsulta, iesRConsulta, areaConsulta, situacaoConsulta, tipoConsulta);
		}
		
		if(ValidatorUtil.isEmpty(projetos)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);
			return null;
		}
		
		mapaCheckedProjeto = new HashMap<PropostaMinterDinter, Boolean>();
		
		return LISTAGEM_MD;
	}

	public List<SelectItem> getTipos(){
		
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0, "-- SELECIONE --"));
		itens.add(new SelectItem(TipoMinterDinter.MINTER, "Minter"));
		itens.add(new SelectItem(TipoMinterDinter.MINTER_INTERNACIONAL, "Minter Internacional"));
		itens.add(new SelectItem(TipoMinterDinter.DINTER, "Dinter"));
		itens.add(new SelectItem(TipoMinterDinter.DINTER_INTERNACIONAL, "Dinter Internacional"));
		itens.add(new SelectItem(TipoMinterDinter.PCI_MINTER, "PCI - Minter"));
		itens.add(new SelectItem(TipoMinterDinter.PCI_MINTER_INTERNACIONAL, "PCI - Minter Internacional"));
		itens.add(new SelectItem(TipoMinterDinter.PCI_DINTER, "PCI - Dinter"));
		itens.add(new SelectItem(TipoMinterDinter.PCI_DINTER_INTERNACIONAL, "PCI - Dinter Internacional"));

		return itens;
	}
	
	/**
	 * Recupera todas as situações dos projetos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		if (tiposSituacoes != null && !tiposSituacoes.isEmpty()){
			return toSelectItens(tiposSituacoes, "id", "nome");
		}

		return toSelectItens(getGenericDao().findAll(TipoSituacaoProjeto.class, "nome", "ASC"), "id", "nome");
	}
	
	public boolean validate() throws Exception{
		
		erros = new ListaMensagens();
		
		confirmacao.validate(getUsuarioLogado().getPessoaFisica(), erros);

		boolean temSelecionado = false;
		for (PropostaMinterDinter p : mapaCheckedProjeto.keySet()){
			if (mapaCheckedProjeto.get(p))
				temSelecionado = true;
		}
		
		if (!temSelecionado)
			erros.addErro("Pelo menos um projeto deve ser selecionado");
		
		if (erros.isEmpty())
			return true;
		else 
			addMensagens(erros);
		
		return false;
	}
	
	/**
	 * Criar os programas minter/dinter a partir dos projetos
	 * @return
	 * @throws Exception
	 */
	public String criarPrograma() throws Exception{
		if (reconsideracao)
			checkTransacao(TRANSACAO_RECONSIDERACAO_MD);
		else
			checkTransacao(TRANSACAO_MD);
		
		if (!validate())
			return null;
		
		List<PropostaMinterDinter> projetos = new ArrayList<PropostaMinterDinter>();
		
		for (PropostaMinterDinter p : mapaCheckedProjeto.keySet())
			if (mapaCheckedProjeto.get(p))
				projetos.add(p);
		
		ListaMensagemNegocio erros = new ListaMensagemNegocio();
		processador.criarProgramas(projetos,erros);

		if (erros.isEmpty())
			addMensagemInformacao("Projetos concluidos com sucesso.");
		else{
			addMensagemAviso("Alguns projetos não poderam ser concluidos. Abaixo são listados os erros que impediram o processo.");
			addMensagens(erros);
		}
		
		return iniciar(reconsideracao);
	}
	
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findEtapasPci(), "id", "nmEtapaAvaliacao");
	}
	
	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}

	public InstituicaoEnsino getIesPromotora() {
		return iesPromotora;
	}

	public void setIesPromotora(InstituicaoEnsino iesPromotora) {
		this.iesPromotora = iesPromotora;
	}

	public InstituicaoEnsino getIesReceptora() {
		return iesReceptora;
	}

	public void setIesReceptora(InstituicaoEnsino iesReceptora) {
		this.iesReceptora = iesReceptora;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public TipoSituacaoProjeto getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProjeto situacao) {
		this.situacao = situacao;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckIesPromotora() {
		return checkIesPromotora;
	}

	public void setCheckIesPromotora(boolean checkIesPromotora) {
		this.checkIesPromotora = checkIesPromotora;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(boolean reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public List<PropostaMinterDinter> getProjetos() {
		return projetos;
	}

	public void setProjetos(List<PropostaMinterDinter> projetos) {
		this.projetos = projetos;
	}

	public Map<PropostaMinterDinter, Boolean> getMapaCheckedProjeto() {
		return mapaCheckedProjeto;
	}

	public void setMapaCheckedProjeto(
			Map<PropostaMinterDinter, Boolean> mapaCheckedProjeto) {
		this.mapaCheckedProjeto = mapaCheckedProjeto;
	}

	public boolean isPrazoReconsideracao() {
		return prazoReconsideracao;
	}

	public void setPrazoReconsideracao(boolean prazoReconsideracao) {
		this.prazoReconsideracao = prazoReconsideracao;
	}

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public EtapaAvaliacaoDto getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacaoDto etapa) {
		this.etapa = etapa;
	}
	
}
