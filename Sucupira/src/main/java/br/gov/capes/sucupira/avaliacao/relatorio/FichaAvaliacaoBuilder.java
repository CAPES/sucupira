package br.gov.capes.sucupira.avaliacao.relatorio;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.CoordenacaoArea;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ClientelaVisita;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;

/**
 * Entidade responsável por montar as informações referentes à Ficha de Avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAvaliacaoBuilder extends AbstractComponentSucupiraReport{

	public static final String RESPOSTA = "Resposta";
	public static final String APROVAR_APOS_DILIGENCIA = "Aprovar Após Diligência";
	public static final String APRECIACAO_APOS_DILIGENCIA = "Apreciação Após Diligência";
	public static final String TITULO = "Título";
	public static final String PARECER_DA_COMISSAO_DE_AREA = "Parecer da comissão de área";
	public final Map<String, Object> map = new LinkedHashMap<>();
	
	private boolean exibirParecerIntermediario = false;
	
	private AbstractFichaAvaliacao conteudo;
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @throws DocumentException 
	 * @throws FileNotFoundException 
	 */
	public FichaAvaliacaoBuilder(AbstractFichaAvaliacao conteudo) throws FileNotFoundException, DocumentException{
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document document) throws DAOException, DocumentException{
		setDocument(document);
		
		FichaAvaliacaoPreenchida ficha = getConteudo().getPreenchimentoFicha();
		
		secaoQuesitos(ficha);
		
		if (getConteudo().isAvaliacaoPrograma())
			secaoQualidadeDados(ficha);
		
		if(ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitosExcelencia()))
			secaoQuesitoExcelencia(ficha);
		
		secaoConceitoNota(ficha);
		
		if(getConteudo().isAvaliacaoPrograma() 
				&& getConteudo().getFicha().getEtapa().getPeriodoAvaliacao().getNmPeriodoAvaliacao()
					.equalsIgnoreCase(ParametroHelper.getInstance().getParametro(ParametrosGerais.PERIODO_AVALIACAO_PROGRAMAS_RELATORIO))) {
			
			addQuebraLinha();
			addTituloTopico("Seguindo procedimento padrão, apresenta-se a seguir a lista com todos os consultores da comissão"
					+ " que atuaram na Avaliação Quadrienal 2025 dos Programas de Pós-Graduação (PPG) desta área. Consultores"
					+ " com vínculo institucional ou impedimentos — seja por conflito de interesse, suspeição ou outras razões"
					+ " previstas na legislação vigente — não participaram da análise, discussão ou deliberação/votação deste PPG.");
			
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getComissaoAvaliacao())) {
			addQuebraLinha();
			addTabela("Membros da Comissão de Avaliação", getIndicesComissao(), getConteudoComissao(ficha.getComissaoAvaliacao()));
		}
		
		if(ValidatorUtil.isNotEmpty(ficha.getConteudoMetadados())){
			addQuebraLinha();
			secaoComplementos(ficha);
		}
		
		if(!getConteudo().isAvaliacaoMinterDinter())
			secaoConceitoNotaCTC(ficha);
		
		if(getConteudo().isAvaliacaoMinterDinter())
			secaoDiligenciaPci((FichaAvaliacaoMinterDinter) getConteudo());
		
		if (ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao()))
			secaoDiligenciaAvaliacao(ficha);
		
		if (ValidatorUtil.isNotEmpty(ficha.getDiligenciasCTC()))
			secaoDiligenciaCTC(ficha);
		
	}

	private void secaoDiligenciaPci(FichaAvaliacaoMinterDinter ficha) throws DocumentException {
		addQuebraLinha();
		
		addSubTitulo("Diligência Documental");
		
		int i = 1;
		for(DiligenciaPci f : ficha.getDiligencias()) {
			addQuebraLinha();
			addTextoNegrito("Diligência Documental " + i++);
			
			addTextoLabelConteudo(new String[]{"Data cadastro"}, new Object[]{f.getDataCadastro()});
			
			addTextoNegrito("Justificativa para solicitação da diligência");
			addTexto(f.getJustificativaSolicitacao());
			
			addTextoNegrito("Justificativa apresentada na resposta à diligência");
			addTexto(f.getJustificativaResposta());
			
		}
		
		
	}

	private void secaoDiligenciaCTC(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraPagina();
		
		addSubTitulo("Diligência(s) do CTC");
		
		for(AbstractDiligencia diligencia : ficha.getDiligenciasCTC()){
			addQuebraLinha();
			addTextoLabelConteudo("Número/Ano", diligencia.getDiligencia().getNumeroAno());
			addTextoLabelConteudo("Tipo de Etapa", diligencia.getDiligencia().getTipoEtapa().getNmTipoEtapa());
			addTextoLabelConteudo("Status", diligencia.getDiligencia().getNomeStatus());
			addTextoLabelConteudo("Data de Solicitação", StringUtil.formataData(diligencia.getDiligencia().getDataCadastro()));
			
			for (SubDiligencia sub : diligencia.getSubDiligencias()){
				addQuebraLinha();
				addTituloTopico(sub.getTipoSubDiligencia().getNome());
				
				if(sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					String dataVisita = "-";
					if (sub.getDataVisita() != null)
						dataVisita = StringUtil.formataData(sub.getDataVisita());
					
					addTextoLabelConteudo("Data da Visita", dataVisita);
				}
				
				addTextoLabelConteudo("Situação Atual", sub.getSituacaoSubDiligencia().getTipo().getNome());
				addTextoLabelConteudo("Justificativa", ValidatorUtil.isNotEmpty(sub.getJustificativa()) ? sub.getJustificativa() : "-");
				if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaFinalizadas())
					addTextoLabelConteudo("Parecer", sub.getSituacaoSubDiligencia().getDescricao());
				else
					addTextoLabelConteudo("Parecer", "-");
			}
			
			addQuebraLinha();
			addLinha();
		}
	}

	private void secaoDiligenciaAvaliacao(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		
		addQuebraPagina();
		addSubTitulo("Diligência(s) da Avaliação");
	
		for(AbstractDiligencia diligencia : ficha.getDiligenciasAvaliacao()){
			addQuebraLinha();
			addTextoLabelConteudo("Número/Ano", diligencia.getDiligencia().getNumeroAno());
			addTextoLabelConteudo("Tipo de Etapa", diligencia.getDiligencia().getTipoEtapa().getNmTipoEtapa());
			addTextoLabelConteudo("Status", diligencia.getDiligencia().getNomeStatus());
			addTextoLabelConteudo("Data de Solicitação", StringUtil.formataData(diligencia.getDiligencia().getDataCadastro()));
			
			for (SubDiligencia sub : diligencia.getSubDiligencias()){
				addQuebraLinha();
				addTituloTopico(sub.getTipoSubDiligencia().getNome());
				
				if(sub.getTipoSubDiligencia().isSubDiligenciaVisita()){
					String dataVisita = "-";
					if (sub.getDataVisita() != null)
						dataVisita = StringUtil.formataData(sub.getDataVisita());
					
					addTextoLabelConteudo("Data da Visita", dataVisita );
				}
				
				addTextoLabelConteudo("Situação Atual", sub.getSituacaoSubDiligencia().getTipo().getNome());
				addTextoLabelConteudo("Justificativa", ValidatorUtil.isNotEmpty(sub.getJustificativa()) ? sub.getJustificativa() : "-");
				if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaFinalizadas())
					addTextoLabelConteudo("Parecer", sub.getSituacaoSubDiligencia().getDescricao());
				else
					addTextoLabelConteudo("Parecer", "-");
				if(sub.getTipoSubDiligencia().isSubDiligenciaVisita() && ValidatorUtil.isNotEmpty(sub.getClientelaVisita())){
					addQuebraLinha();
					addTabela("Comissão da Visita", getIndicesComissao(), getConteudoComissaoVisita(sub.getClientelaVisita()));
				}
			}
			
			
			if (ValidatorUtil.isNotEmpty(diligencia.getComissaoSolicitante())){
				addQuebraLinha();
				addTabela("Comissão Solicitante", getIndicesComissao(), getConteudoComissao(diligencia.getComissaoSolicitante()));
			}
			
			addQuebraLinha();
			addLinha();
		}
	}

	private void secaoConceitoNotaCTC(FichaAvaliacaoPreenchida ficha) throws DocumentException, DAOException {
		boolean isAPCN = getConteudo().isAvaliacaoCursosNovos() 
				&& (ValidatorUtil.isNotEmpty(((FichaAvaliacaoProposta) getConteudo()).getDataHomologacao()) || ValidatorUtil.isNotEmpty(ficha.getJustificativaCtc()));
		boolean isPrograma = getConteudo().isAvaliacaoPrograma() 
				&& (ValidatorUtil.isNotEmpty(((FichaAvaliacaoPrograma) getConteudo()).getDataHomologacao()) || ValidatorUtil.isNotEmpty(ficha.getJustificativaCtc()));
		boolean isHabilitaNotaCTC = isAPCN && ParametroAvaliacaoHelper.getInstance().getParametroBoolean(ParametrosGeraisAvaliacao.HABILITAR_NOTA_CTC);
		
		Map<String,Object> notaMap = new LinkedHashMap<>();
		if (isAPCN || (isPrograma && !ficha.isCoordenadorArea()) || (isPrograma && ficha.isCoordenadorArea() && 
								ficha.getDataDisponivel() != null && !CalendarUtil.isPosteriorDataAtual(ficha.getDataDisponivel()))) {
			if((ficha.isCoordenadorArea() && ValidatorUtil.isNotEmpty(ficha.getJustificativaCtc()) && ficha.getDataDisponivel() != null) || !ficha.isCoordenadorArea()) {
		
				addQuebraLinha();
				
				addSubTitulo("Parecer do CTC sobre o mérito da proposta");
				
				if (exibirParecerIntermediario && ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator())){
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					
					addSubTituloTopico("Parecer do Primeiro Relator");
					if (isAPCN){
						Map<String,Object> apcnMap = new LinkedHashMap<>();
						if(getConteudo().isPossuiMestrado()){
							addTituloTopico("Mestrado");
							if (isHabilitaNotaCTC) {
								addTextoLabelConteudo(new String[]{"Nota","Aprovar"}, new Object[]{getValorNota(ficha.getParecerPrimeiroRelator().getNotaMestrado()), ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO"});
								apcnMap.put("Nota", getValorNota(ficha.getParecerPrimeiroRelator().getNotaMestrado()));
							} else {
								addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO"});
							}
							apcnMap.put("Aprovar", ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO");
							parecerMap.put("Mestrado", apcnMap);
							
							addQuebraLinha();
						}
						
						if(getConteudo().isPossuiDoutorado()){
							addTituloTopico("Doutorado");
							if (isHabilitaNotaCTC) {
								addTextoLabelConteudo(new String[]{"Nota","Aprovar"}, new Object[]{getValorNota(ficha.getParecerPrimeiroRelator().getNotaDoutorado()), ficha.getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO"});
								apcnMap.put("Nota", getValorNota(ficha.getParecerPrimeiroRelator().getNotaDoutorado()));
							} else {
								addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO"});
							}
							
							apcnMap.put("Aprovar", ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO");
							parecerMap.put("Doutorado", apcnMap);
							addQuebraLinha();
						}
					}
					if (isPrograma){
						addTextoLabelConteudo("Nota", getValorNota(ficha.getParecerPrimeiroRelator().getNotaMestrado()));
						parecerMap.put("Nota", getValorNota(ficha.getParecerPrimeiroRelator().getNotaMestrado()));
						addQuebraLinha();
					}
					
					addTextoNegrito("Apreciação");
					addTexto(ficha.getParecerPrimeiroRelator().getTexto());
					
					parecerMap.put("Apreciação",ficha.getParecerPrimeiroRelator().getTexto());
					
					notaMap.put("Parecer do Primeiro Relator", parecerMap);
					addQuebraLinha();
				}
				
				if (exibirParecerIntermediario && ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator())){
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					
					addSubTituloTopico("Parecer do Segundo Relator");
					
					if (isAPCN){
						Map<String,Object> apcnMap = new LinkedHashMap<>();
						if(getConteudo().isPossuiMestrado()){
							addTituloTopico("Mestrado");
							if (isHabilitaNotaCTC) {
								addTextoLabelConteudo(new String[]{"Nota","Aprovar"}, new Object[]{getValorNota(ficha.getParecerSegundoRelator().getNotaMestrado()), ficha.getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO"});
								apcnMap.put("Nota", getValorNota(ficha.getParecerSegundoRelator().getNotaMestrado()));
							} else
								addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO"});
							
							apcnMap.put("Aprovar", ficha.getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO");
							parecerMap.put("Mestrado", apcnMap);
							addQuebraLinha();
						}
						
						if(getConteudo().isPossuiDoutorado()){
							addTituloTopico("Doutorado");
							if (isHabilitaNotaCTC) {
								addTextoLabelConteudo(new String[]{"Nota","Aprovar"}, new Object[]{getValorNota(ficha.getParecerSegundoRelator().getNotaDoutorado()), ficha.getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO"});
								apcnMap.put("Nota", getValorNota(ficha.getParecerSegundoRelator().getNotaDoutorado()));
							} else
								addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO"});
							
							apcnMap.put("Aprovar", ficha.getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO");
							parecerMap.put("Doutorado", apcnMap);
							addQuebraLinha();
						}
					}
					
					if (isPrograma){
						addTextoLabelConteudo("Nota", getValorNota(ficha.getParecerSegundoRelator().getNotaMestrado()));
						parecerMap.put("Nota", getValorNota(ficha.getParecerSegundoRelator().getNotaMestrado()));
						addQuebraLinha();
					}
					
					addTextoNegrito("Apreciação");
					addTexto(ficha.getParecerSegundoRelator().getTexto());
					
					parecerMap.put("Apreciação",ficha.getParecerSegundoRelator().getTexto());
					
					notaMap.put("Parecer do Segundo Relator", parecerMap);
					addQuebraLinha();
				}
				
				addSubTituloTopico("Parecer Final");
				Map<String,Object> parecerMap = new LinkedHashMap<>();
				if (isAPCN){
					Map<String,Object> apcnMap = new LinkedHashMap<>();
					if(getConteudo().isPossuiMestrado()){
						addTituloTopico("Mestrado");
						if (isHabilitaNotaCTC) {
							addTextoLabelConteudo(new String[]{"Nota","Aprovar"},  new Object[]{getValorNota(ficha.getNotaCtc()), ficha.isAprovadaCtc() ? "SIM" : "NÃO"});
							apcnMap.put("Nota", getValorNota(ficha.getNotaCtc()));
						} else
							addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.isAprovadaCtc() ? "SIM" : "NÃO"});
						
						apcnMap.put("Aprovar", ficha.isAprovadaCtc() ? "SIM" : "NÃO");
						parecerMap.put("Mestrado", apcnMap);
						addQuebraLinha();
					}
					
					if(getConteudo().isPossuiDoutorado()){
						addTituloTopico("Doutorado");
						if (isHabilitaNotaCTC) {
							addTextoLabelConteudo(new String[]{"Nota","Aprovar"}, new Object[]{getValorNota(ficha.getNotaDoutoradoCtc()), ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO"});
							apcnMap.put("Nota", getValorNota(ficha.getNotaDoutoradoCtc()));
						} else
							addTextoLabelConteudo(new String[]{"Aprovar"}, new Object[]{ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO"});
	
						apcnMap.put("Aprovar", ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO");
						parecerMap.put("Doutorado", apcnMap);
						addQuebraLinha();
					}
				}
				if (isPrograma) {
					addTextoLabelConteudo("Nota", getValorNota(ficha.getNotaCtc()));
					parecerMap.put("Nota", getValorNota(ficha.getNotaCtc()));
					
					FichaAvaliacaoHelper helper = BeanUtil.getBean(FichaAvaliacaoHelper.class);
					if (helper.isExibiDesmembramentoCursoCTC(conteudo)) {
						addTextoLabelConteudo("Descredenciar curso de doutorado?", ((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoCtc() ? "SIM" : "NÃO");
						parecerMap.put("Descredenciar curso de doutorado?", ((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoCtc() ? "SIM" : "NÃO");					
					}
					addQuebraLinha();
				}
				
				addTextoNegrito("Apreciação");
				
				try {
					if (ParecerCtcHelper.isConjuntoPareceres(ficha.getJustificativaCtc())) {
						addTexto(ParecerCtcHelper.getParecerFinal(ficha.getJustificativaCtc()).getTexto());
						parecerMap.put("Apreciação",ParecerCtcHelper.getParecerFinal(ficha.getJustificativaCtc()).getTexto());
					} else {
						addTexto(ficha.getJustificativaCtc());
						parecerMap.put("Apreciação",ficha.getJustificativaCtc());
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
			
				notaMap.put("Parecer Final", parecerMap);
			}
		}
		map.put("Parecer do CTC sobre o mérito da proposta", notaMap);
	}

	private void secaoComplementos(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraLinha();
		
		List<Map<String,Object>> complementoList = new ArrayList<>();
		addSubTitulo("Complementos");
		for(FichaAvaliacaoPreencMetadado metadado : ficha.getConteudoMetadados()){
			
			Map<String,Object> itemMap = new LinkedHashMap<>();
			addTextoNegrito(metadado.getDetalhe().getNmDetalheMetadadoPrograma());
			itemMap.put("Pergunta", metadado.getDetalhe().getNmDetalheMetadadoPrograma());
			if (metadado.getDetalhe().isInHabilitaConteudo()) {
				if (ValidatorUtil.isNotEmpty(metadado.getDetalhe().getDescricao())) {
					if (ValidatorUtil.isNotEmpty(metadado.getConteudo())) {
						addTexto("Sim");
						itemMap.put(RESPOSTA, "Sim");
						
						Map<String,Object> justificativaMap = new LinkedHashMap<>();
						addTextoNegrito(metadado.getDetalhe().getDescricao());
						justificativaMap.put("Pergunta",metadado.getDetalhe().getDescricao());
						addTexto(metadado.getConteudo());
						justificativaMap.put(RESPOSTA,metadado.getConteudo());
						
						itemMap.put("Complemento", justificativaMap);
					} else {
						addTexto("Não");
						itemMap.put(RESPOSTA, metadado.getConteudo());
					}
				} else {
					addTexto(metadado.getConteudo());
					itemMap.put(RESPOSTA, metadado.getConteudo());
				}
			} else {
				addTexto(metadado.getConteudo());
				itemMap.put(RESPOSTA, metadado.getConteudo());
			}
			
			complementoList.add(itemMap);
		}
		
		map.put("Complementos", complementoList);
	}

	private void secaoConceitoNota(FichaAvaliacaoPreenchida ficha) throws DocumentException, DAOException {
		addQuebraLinha();
		
		if (getConteudo().isAvaliacaoCursosNovos())
			addSubTitulo("Parecer da comissão de área sobre o mérito da proposta");
		else if (getConteudo().isAvaliacaoMinterDinter())
			addSubTitulo("Parecer da comissão de área sobre o mérito do projeto");
		else if (getConteudo().isAvaliacaoPrograma())
			addSubTitulo("Parecer da comissão de área sobre o mérito do programa");
		else
			addSubTitulo("Parecer da comissão de área sobre o mérito");
		
		addQuebraLinha();
		
		List<AbstractDiligencia> listaDiligencias = ficha.getDiligenciasAvaliacao();
		
		boolean temDiligenciaRespondidaRecusada=false;
		if(ValidatorUtil.isNotEmpty(listaDiligencias)) {
		for(AbstractDiligencia diligencia: listaDiligencias) {
			if (diligencia.getDiligencia().getStatusDiligencia()==Diligencia.DILIGENCIA_RESPONDIDA_RECUSADA) {
				temDiligenciaRespondidaRecusada=true;
			}
		}
	}
		
		if(getConteudo().isAvaliacaoCursosNovos() && (ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao()) && !temDiligenciaRespondidaRecusada)) {
			
			String[] indices = new String[]{"Quesitos de Avaliação","Peso","Avaliação", "Avaliação Após Diligência"};
			String[][] valores = new String[ficha.getPreenchimentoQuesitos().size()][3];
			for(int i = 0 ; i < ficha.getPreenchimentoQuesitos().size() ; i++){
				valores[i] = new String[]{ficha.getPreenchimentoQuesitos().get(i).getQuesitoFicha().getNome(),
									   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getQuesito()) ? String.valueOf(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()) : "-",
									   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao().getNome() : "-",
									   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissaoAposDiligencia()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissaoAposDiligencia().getNome() : "-"};
			}

			addTextosTabular(indices, valores, new int[]{70,11,11,11}, true);
		} else {
			String[] indices = new String[]{"Quesitos de Avaliação","Peso","Avaliação"};
			String[][] valores = new String[ficha.getPreenchimentoQuesitos().size()][3];
			for(int i = 0 ; i < ficha.getPreenchimentoQuesitos().size() ; i++){
				String valorQuesito = "-";
				if (ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getQuesito()) &&
					ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()!=0.00) {
					valorQuesito = String.valueOf(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso());
				}
				valores[i] = new String[]{ficha.getPreenchimentoQuesitos().get(i).getQuesitoFicha().getNome(),
						valorQuesito,
					    ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao().getNome() : "-"};
			}
			
			addTextosTabular(indices, valores, new int[]{70,15,15}, true);
		}

		
		addQuebraLinha();
		
		Map<String,Object> mapNota = new LinkedHashMap<>();
		if (!getConteudo().isAvaliacaoPrograma()){
			if(getConteudo().isPossuiMestrado()){
				addTituloTopico("Mestrado");
				mapNota.put("Mestrado", new LinkedHashMap<String,Object>());
				
				if (ValidatorUtil.isNotEmpty(ficha.getNota()) && getConteudo().isAvaliacaoCursosNovos()) {
					addTextoLabelConteudo("Nota", getValorNota(ficha.getNota()));
					((Map<String,Object>) mapNota.get("Mestrado")).put("Nota", getValorNota(ficha.getNota()));
				}
				addTextoLabelConteudo("Aprovar", ficha.isAprovada() ? "SIM" : "NÃO");
				((Map<String,Object>) mapNota.get("Mestrado")).put("Aprovar", ficha.isAprovada() ? "SIM" : "NÃO");
				
				if(getConteudo().isAvaliacaoCursosNovos() && listaDiligencias!=null && !listaDiligencias.isEmpty() && !temDiligenciaRespondidaRecusada) {
					addTextoLabelConteudo(APROVAR_APOS_DILIGENCIA, ficha.isAprovadaAposDiligencia() ? "SIM" : "NÃO");
					((Map<String,Object>) mapNota.get("Mestrado")).put(APROVAR_APOS_DILIGENCIA, ficha.isAprovadaAposDiligencia() ? "SIM" : "NÃO");
				}
				
				addQuebraLinha();
			}
			
			if(getConteudo().isPossuiDoutorado()){
				addTituloTopico("Doutorado");
				mapNota.put("Mestrado", new LinkedHashMap<String,Object>());
				
				if (ValidatorUtil.isNotEmpty(ficha.getNotaDoutorado()) && getConteudo().isAvaliacaoCursosNovos()) {
					addTextoLabelConteudo("Nota", getValorNota(ficha.getNotaDoutorado()));
					((Map<String,Object>) mapNota.get("Mestrado")).put("Nota", getValorNota(ficha.getNotaDoutorado()));
				}
				addTextoLabelConteudo("Aprovar", ficha.isAprovadaDoutorado() ? "SIM" : "NÃO");
				((Map<String,Object>) mapNota.get("Mestrado")).put("Aprovar", ficha.isAprovadaDoutorado() ? "SIM" : "NÃO");
				
				if(getConteudo().isAvaliacaoCursosNovos() && listaDiligencias!=null && !listaDiligencias.isEmpty() && !temDiligenciaRespondidaRecusada) {
					addTextoLabelConteudo(APROVAR_APOS_DILIGENCIA, ficha.isAprovadaDoutoradoAposDiligencia() ? "SIM" : "NÃO");
					((Map<String,Object>) mapNota.get("Mestrado")).put(APROVAR_APOS_DILIGENCIA, ficha.isAprovadaDoutoradoAposDiligencia() ? "SIM" : "NÃO");
				}
				
				addQuebraLinha();
			}
		} else {
			addTextoLabelConteudo("Nota", getValorNota(ficha.getNota()));
			mapNota.put("Nota", getValorNota(ficha.getNota()));
			

		}
		
		addTextoNegrito("Apreciação");
		
		addTexto(ficha.getConceitoNota());
		mapNota.put("Apreciação", ficha.getConceitoNota());
		
		if (getConteudo().isAvaliacaoCursosNovos() && listaDiligencias!=null && listaDiligencias.size()>0 && !temDiligenciaRespondidaRecusada) {
			addQuebraLinha();
			
			addTextoNegrito(APRECIACAO_APOS_DILIGENCIA);
			
			addTexto(ficha.getConceitoNotaAposDiligencia());
			mapNota.put(APRECIACAO_APOS_DILIGENCIA, ficha.getConceitoNotaAposDiligencia());
		}
		
		if (getConteudo().isAvaliacaoCursosNovos())
			map.put("Parecer da comissão de área sobre o mérito da proposta",mapNota);
		else if (getConteudo().isAvaliacaoMinterDinter())
			map.put("Parecer da comissão de área sobre o mérito do projeto",mapNota);
		else if (getConteudo().isAvaliacaoPrograma())
			map.put("Parecer da comissão de área sobre o mérito do programa",mapNota);
		else
			map.put("Parecer da comissão de área sobre o mérito",mapNota);
	}

	private void secaoQuesitoExcelencia(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraLinha();
		
		addSubTitulo("Quesitos de Excelência");
		List<Map<String, Object>> listQuesitos = new ArrayList<>();
		for(FichaPreenchidaQuesito q : ficha.getPreenchimentoQuesitosExcelencia()){
			Map<String, Object> mapQuesito = new LinkedHashMap<>();
			
			addTituloTopico(q.getQuesitoFicha().getNome());
			mapQuesito.put(TITULO, q.getQuesitoFicha().getNome());
			mapQuesito.put("Peso", String.valueOf(q.getQuesito().getPeso()));
			addQuebraLinha();
			
			List<Map<String, Object>> listItens = new ArrayList<>();
			String[] indices = new String[]{"Itens de Avaliação","Peso","Avaliação"};
			String[][] valores = new String[q.getPreenchimentoItens().size()][3];
			for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
				valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
						ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
						ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-"};
				
				Map<String, Object> mapItem = new LinkedHashMap<>();
				mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
				mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
				mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
				
				listItens.add(mapItem);
			}

			addTextosTabular(indices, valores, new int[]{70,15,15}, true);
			
			addQuebraLinha();
			
			addTextoLabelConteudo("Conceito da Comissão", ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
			mapQuesito.put("Conceito da Comissão", ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
			
			String apreciacao = "-";
			if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
				apreciacao = q.getApreciacao();
			}
			
			addTextoLabelConteudo("Apreciação",apreciacao);
			mapQuesito.put("Apreciação",apreciacao);
			
			mapQuesito.put("Itens de Avaliação", listItens);
			
			listQuesitos.add(mapQuesito);
			
			addQuebraLinha();
		}
		
		if (!map.containsKey(PARECER_DA_COMISSAO_DE_AREA))
			map.put(PARECER_DA_COMISSAO_DE_AREA, new LinkedHashMap<String,Object>());
			
		((Map<String,Object>) map.get(PARECER_DA_COMISSAO_DE_AREA)).put("Quesitos de Excelência", listQuesitos);
	}

	private void secaoQualidadeDados(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraLinha();
		
		addSubTitulo("Qualidade dos Dados");
		
		Map<String, Object> mapQualidade = new LinkedHashMap<>();
		
		List<Map<String,Object>> listQuesitos = new ArrayList<>();
		String[] indices = new String[]{"Quesitos de Avaliação","Peso","Avaliação"};
		String[][] valores = new String[ficha.getPreenchimentoQualidade().size()][3];
		for(int i = 0 ; i < ficha.getPreenchimentoQualidade().size() ; i++){
			valores[i] = new String[]{ficha.getPreenchimentoQualidade().get(i).getQuesitoFicha().getNome(),
								   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) : "-",
								   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome() : "-"};
			Map<String, Object> mapQuesito = new LinkedHashMap<>();
			mapQuesito.put(TITULO, ficha.getPreenchimentoQualidade().get(i).getQuesitoFicha().getNome());
			mapQuesito.put("Peso", ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) : "-");
			mapQuesito.put("Avaliação", ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome() : "-");
			listQuesitos.add(mapQuesito);
		}
		
		addQuebraLinha();

		addTextosTabular(indices, valores, new int[]{70,15,15}, true);
		mapQualidade.put("Quesitos de Avaliação", listQuesitos);
		
		addQuebraLinha();
		
		addTextoLabelConteudo("Conceito da Comissão",ValidatorUtil.isNotEmpty(ficha.getConceitoQualidade()) ? ficha.getConceitoQualidade().getNome():"-");
		mapQualidade.put("Conceito da Comissão",ValidatorUtil.isNotEmpty(ficha.getConceitoQualidade()) ? ficha.getConceitoQualidade().getNome():"-");
		
		String apreciacao = "-";
		if(ValidatorUtil.isNotEmpty(ficha.getQualidadeDados())) {
			apreciacao = ficha.getQualidadeDados();
		}
		addQuebraLinha();
		
		addTextoLabelConteudo("Apreciação",apreciacao);
		mapQualidade.put("Apreciação",apreciacao);
		
		map.put("Qualidade dos Dados", mapQualidade);
	}

	private void secaoQuesitos(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraLinha();
		
		addSubTitulo(PARECER_DA_COMISSAO_DE_AREA);
		
		List<Map<String, Object>> listQuesitos = new ArrayList<>();
		if(ValidatorUtil.isEmpty(ficha.getDiligenciasAvaliacao())) {
			
			for(FichaPreenchidaQuesito q : ficha.getPreenchimentoQuesitos()){
				
				Map<String, Object> mapQuesito = new LinkedHashMap<>();
				
				addTituloTopico(q.getQuesitoFicha().getNome());
				mapQuesito.put(TITULO, q.getQuesitoFicha().getNome());
				mapQuesito.put("Peso", String.valueOf(q.getQuesito().getPeso()));				
				
				List<Map<String, Object>> listItens = new ArrayList<>();
				String[] indices = new String[]{"Itens de Avaliação","Peso","Avaliação"};
				String[][] valores = new String[q.getPreenchimentoItens().size()][3];
				for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
					valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-"};
					
					Map<String, Object> mapItem = new LinkedHashMap<>();
					mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
					mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
					mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
					
					listItens.add(mapItem);
				}
	
				addQuebraLinha();
				
				addTextosTabular(indices, valores, new int[]{70,15,15}, true);
				
				addQuebraLinha();
				
				addTextoLabelConteudo("Conceito da Comissão",
						ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				mapQuesito.put("Conceito da Comissão",
						ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				
				String apreciacao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
					apreciacao = q.getApreciacao();
				}
				
				addTextoLabelConteudo("Apreciação",apreciacao);
				mapQuesito.put("Apreciação",apreciacao);
				
				mapQuesito.put("Itens de Avaliação", listItens);
				
				listQuesitos.add(mapQuesito);
				
				addQuebraLinha();
			}
		} else {
			
			for(FichaPreenchidaQuesito q : ficha.getPreenchimentoQuesitos()){
				Map<String, Object> mapQuesito = new LinkedHashMap<>();
				
				addTituloTopico(q.getQuesitoFicha().getNome());
				mapQuesito.put(TITULO, q.getQuesitoFicha().getNome());
				mapQuesito.put("Peso", String.valueOf(q.getQuesito().getPeso()));
				
				List<AbstractDiligencia> listaDiligencias = ficha.getDiligenciasAvaliacao();
				
				boolean temDiligenciaRespondidaRecusada=false;
				for(AbstractDiligencia diligencia: listaDiligencias) {
					if (diligencia.getDiligencia().getStatusDiligencia()==Diligencia.DILIGENCIA_RESPONDIDA_RECUSADA) {
						temDiligenciaRespondidaRecusada=true;
					}
				}
				List<Map<String, Object>> listItens = new ArrayList<>();
				if (!temDiligenciaRespondidaRecusada) {
					String[] indices = new String[]{"Itens de Avaliação", "Peso", "Avaliação", "Avaliação Após Diligência"};
					String[][] valores = new String[q.getPreenchimentoItens().size()][3];
					for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
						valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
								ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
								ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-",
								ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia()) ? q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia().getNome() : "-"		};
						
						Map<String, Object> mapItem = new LinkedHashMap<>();
						mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
						mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
						mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
						
						listItens.add(mapItem);
					}
					addQuebraLinha();
					
					addTextosTabular(indices, valores, new int[]{70,11,11,11}, true);					
				}else{
					String[] indices = new String[]{"Itens de Avaliação", "Peso", "Avaliação"};
					String[][] valores = new String[q.getPreenchimentoItens().size()][3];
					for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
						valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
								ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
								ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-"};
						
						Map<String, Object> mapItem = new LinkedHashMap<>();
						mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
						mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
						mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
						
						listItens.add(mapItem);
					}
					addQuebraLinha();
					
					addTextosTabular(indices, valores, new int[]{70,11,11}, true);
				}
				
				addQuebraLinha();
				
				addTextoLabelConteudo("Conceito da Comissão",
						ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				mapQuesito.put("Conceito da Comissão",
						ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				
				if (!temDiligenciaRespondidaRecusada) { 
					addTextoLabelConteudo("Conceito da Comissão Após Diligência",
							ValidatorUtil.isNotEmpty(q.getConceitoComissaoAposDiligencia()) ? q.getConceitoComissao().getNome() : "-");
					mapQuesito.put("Conceito da Comissão Após Diligência",
							ValidatorUtil.isNotEmpty(q.getConceitoComissaoAposDiligencia()) ? q.getConceitoComissao().getNome() : "-");
				}
				
				String apreciacao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
					apreciacao = q.getApreciacao();
				}
				
				addTextoLabelConteudo("Apreciação",apreciacao);
				mapQuesito.put("Apreciação",apreciacao);

				if (listaDiligencias!=null && listaDiligencias.size()>0 &&!temDiligenciaRespondidaRecusada) {
					addTextoLabelConteudo(APRECIACAO_APOS_DILIGENCIA, ValidatorUtil.isNotEmpty(q.getApreciacaoAposDiligencia()) ? q.getApreciacaoAposDiligencia() : "-");
					mapQuesito.put(APRECIACAO_APOS_DILIGENCIA, ValidatorUtil.isNotEmpty(q.getApreciacaoAposDiligencia()) ? q.getApreciacaoAposDiligencia() : "-");
				}
				
				
				mapQuesito.put("Itens de Avaliação", listItens);
				
				listQuesitos.add(mapQuesito);
				
				addQuebraLinha();
			}
		}
		
		if (!map.containsKey(PARECER_DA_COMISSAO_DE_AREA))
			map.put(PARECER_DA_COMISSAO_DE_AREA, new LinkedHashMap<String,Object>());
		((Map<String,Object>) map.get(PARECER_DA_COMISSAO_DE_AREA)).put("Quesitos de Avaliação", listQuesitos);
		
	}
	
	/**
	 * Responsável por retornar os dados sobre comissão
	 * 
	 * @return
	 */
	public String[] getIndicesComissao(){
		return new String[]{"Nome", "Instituição"};
	}
	
	/**
	 * Responsável por retornar o conteúdo de comissão
	 * 
	 * @param comissao
	 * @return
	 */
	public List<Object[]> getConteudoComissao(List<ContextoRelacionamento> comissao){
		List<Object[]> lista = new ArrayList<Object[]>();
		for(ContextoRelacionamento contRel : comissao){
		
			lista.add(new Object[]{contRel.toString(), contRel.getRelacionamento().getSuperPapel().getPessoa().getNmPessoa()});
		}
		return lista;
	}

	/**
	 * Responsável por retornar o conteúdo de comissão visita
	 * 
	 * @param comissao
	 * @return
	 */
	public List<Object[]> getConteudoComissaoVisita(ClientelaVisita clientela){
		List<Object[]> lista = new ArrayList<Object[]>();
		if (ValidatorUtil.isNotEmpty(clientela.getConsultores())){
			CoordenacaoArea coordenador = null; 
			CoordenacaoArea adjunto = null; 
			CoordenacaoArea adjuntoProf = null;
			
			if (ValidatorUtil.isNotEmpty(clientela.getCoordenadores())){
				if (clientela.getCoordenadores().containsKey(CoordenacaoArea.TIPO_COORDENADOR))
					coordenador = clientela.getCoordenadores().get(CoordenacaoArea.TIPO_COORDENADOR);
				
				if (clientela.getCoordenadores().containsKey(CoordenacaoArea.TIPO_ADJUNTO))
					adjunto = clientela.getCoordenadores().get(CoordenacaoArea.TIPO_ADJUNTO);
				
				if (clientela.getCoordenadores().containsKey(CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL))
					adjuntoProf = clientela.getCoordenadores().get(CoordenacaoArea.TIPO_ADJUNTO_PROFISSIONAL);
			}
			
			for(RelacionamentoPessoa Rel : clientela.getConsultores()){
				
				lista.add(new Object[]{verificaTituloArea(Rel.getSubPapel().getPessoa(),coordenador,adjunto,adjuntoProf), 
						Rel.getSuperPapel().getPessoa().getNmPessoa()});
			}
		}
		return lista;
	}
	
	/**
	 * Método responsável por retornar o topo de coordenador
	 * 
	 * @param consultor
	 * @return
	 */
	private String verificaTituloArea (Pessoa consultor, CoordenacaoArea coordenador, CoordenacaoArea adjunto, CoordenacaoArea adjuntoProf){
		String nmConsultor = consultor.getNmPessoa();
		
		if (ValidatorUtil.isNotEmpty(coordenador) &&
				coordenador.getRelacionamentoPessoa().getPessoa().equals(consultor))
			nmConsultor += " ("+coordenador.getTituloFuncao()+")";
		else if (ValidatorUtil.isNotEmpty(adjunto) && 
				adjunto.getRelacionamentoPessoa().getPessoa().equals(consultor))
			nmConsultor += " ("+adjunto.getTituloFuncao()+")";
		else if (ValidatorUtil.isNotEmpty(adjuntoProf) && 
				adjuntoProf.getRelacionamentoPessoa().getPessoa().equals(consultor))
			nmConsultor += " ("+adjunto.getTituloFuncao()+")";
		
		return nmConsultor;
	}
	

	public AbstractFichaAvaliacao getConteudo() {
		return conteudo;
	}

	public void setConteudo(AbstractFichaAvaliacao conteudo) {
		this.conteudo = conteudo;
	}
	
	public String getValorNota(long nota) {
		if (nota == 0)
			return "-";
		return String.valueOf(nota);
	}
	
}