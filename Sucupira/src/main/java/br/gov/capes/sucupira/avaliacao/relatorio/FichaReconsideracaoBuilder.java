package br.gov.capes.sucupira.avaliacao.relatorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Phrase;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.BeanUtil;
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
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;

public class FichaReconsideracaoBuilder extends AbstractComponentSucupiraReport{

	public static final String RESPOSTA = "Resposta";
	public static final String JUSTIFICATIVA_APOS_DILIGENCIA = "Justificativa Após Diligência";
	public static final String JUSTIFICATIVA_NA_RECONSIDERACAO = "Justificativa na reconsideração";
	public static final String TITULO = "Título";
	public static final String PARECER_DA_COMISSAO_DE_AREA = "Parecer da comissão de área";
	public static final String JUSTIFICATIVA_RECONSIDERACAO = "Justificativa Reconsideração";
	public final Map<String, Object> map = new LinkedHashMap<>();
	
	private boolean exibirParecerIntermediario = false;
	
	private AbstractFichaAvaliacao conteudo;
	private static final String JUSTIFICATICA_FASE_AVALIACAO = "Justificativa na Fase de Avaliação";
	private static final String JUSTIFICATIVA_FASE_RECONSIDERACAO = "Justificativa na Fase de Reconsideração";
	private static final String DESCREDENCIAR_DOUTORADO =  "Descredenciar curso de doutorado?";
	
	public FichaReconsideracaoBuilder(AbstractFichaAvaliacao conteudo) {
		this.conteudo = conteudo;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document document) throws DocumentException, DAOException {
		setDocument(document);
		
		FichaAvaliacaoPreenchida ficha = getConteudo().getPreenchimentoFicha();
		
		secaoQuesito(ficha);
		
		if (getConteudo().isAvaliacaoPrograma())
			secaoQualidadeDados(ficha);
		
		if(ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitosExcelencia()))
			secaoQuesitoExcelencia(ficha);

		secaoNota(ficha);
		
		if(ValidatorUtil.isNotEmpty(ficha.getConteudoMetadados())){
			secaoComplemento(ficha);
		}
		
		addQuebraLinha();
		
		if (!getConteudo().isAvaliacaoMinterDinter()) {
			if((ficha.isCoordenadorArea() && (ValidatorUtil.isNotEmpty(ficha.getReconsideracao()) && ficha.getReconsideracao().getDataDisponivel() != null)) || !ficha.isCoordenadorArea()) {
				secaoCTC(ficha);
			}
			
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao()))
			secaoDiligenciaAvaliacao(ficha);
		
		if (ValidatorUtil.isNotEmpty(ficha.getDiligenciasCTC())){
			secaoDiligenciaCTC(ficha);
		}
		
		if(getConteudo().isAvaliacaoPrograma() && !ficha.isPublico())
			secaoReconsideracao(ficha);
	}

	private void secaoDiligenciaCTC(FichaAvaliacaoPreenchida ficha)
			throws DocumentException {
		addQuebraPagina();
		
		addSubTitulo("Diligência(s) da Avaliação - CTC");
		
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
	
	private void secaoReconsideracao(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addQuebraLinha();
		
		addSubTitulo("Solicitação da Reconsideração");
		
		addTextoNegrito("Justificativa");
		addTexto(ficha.getReconsideracao().getParecer());
		
		addTextoNegrito("Parecer da Pró-Reitoria");
		addTexto(ficha.getReconsideracao().getParecerProReitor());
	}

	private void secaoDiligenciaAvaliacao(FichaAvaliacaoPreenchida ficha)
			throws DocumentException {
		addQuebraPagina();
		
		addSubTitulo("Diligência(s) da Avaliação");
		
		for(AbstractDiligencia diligencia : ficha.getDiligenciasAvaliacao()){
			addQuebraLinha(3);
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
				if (sub.getSituacaoSubDiligencia().getTipo().isHomologadoCoordenadorArea())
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

	private void secaoCTC(FichaAvaliacaoPreenchida ficha) throws DocumentException, DAOException {
		addSubTitulo("Parecer do CTC sobre o mérito da proposta");
		
		boolean isHabilitaNotaCTC = getConteudo().isAvaliacaoCursosNovos() && ParametroAvaliacaoHelper.getInstance().getParametroBoolean(ParametrosGeraisAvaliacao.HABILITAR_NOTA_CTC);
		
		Map<String,Object> notaMap = new LinkedHashMap<>();
		if (exibirParecerIntermediario && ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getParecerPrimeiroRelator())){
			addSubTituloTopico("Parecer do Primeiro Relator");
			Map<String,Object> parecerMap = new LinkedHashMap<>();
			if (getConteudo().isAvaliacaoCursosNovos()) {
				if(getConteudo().isPossuiMestrado()){
					addTituloTopico("Mestrado");
					
					addQuebraLinha();
					
					String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresMestrado = null;
					
					int i = 0;
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					if(isHabilitaNotaCTC){
						valoresMestrado = new Phrase[2][3];
						valoresMestrado[i++] = new Phrase[] {SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaMestrado()) : "-"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado()))};
						
						avaliacoaMap.put("Nota", ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaMestrado()) : "-");
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado()));
					} else {
						valoresMestrado = new Phrase[1][3];
					}
					valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? (ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO") : "-"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO")};
					
					addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
					
					avaliacoaMap.put("Aprovar", ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? (ficha.getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO") : "-");
					reconMap.put("Aprovar", ficha.getReconsideracao().getParecerPrimeiroRelator().isAprovacaoMestrado() ? "SIM" : "NÃO");
					
					Map<String,Object> apcnMap = new LinkedHashMap<>();
					apcnMap.put("Avaliação", avaliacoaMap);
					apcnMap.put("Reconsideração", reconMap);
					
					parecerMap.put("Mestrado", apcnMap);
				}
				
				if(getConteudo().isPossuiDoutorado()){
					addTituloTopico("Doutorado");
					addQuebraLinha();
					
					String[] indicesDoutorado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresDoutorado = null;
					
					int i = 0;
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					if(isHabilitaNotaCTC){
						valoresDoutorado = new Phrase[2][3];
						valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaDoutorado()) : "-"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaDoutorado()))};
						
						avaliacoaMap.put("Nota", ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaDoutorado()) : "-");
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaDoutorado()));
					} else {
						valoresDoutorado = new Phrase[1][3];
					}
					valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? (ficha.getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO") : "-"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO")};
					
					avaliacoaMap.put("Aprovar", ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? (ficha.getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO") : "-");
					reconMap.put("Aprovar", ficha.getReconsideracao().getParecerPrimeiroRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO");
					
					addTextosTabular(indicesDoutorado, valoresDoutorado, new int[]{60,20,20}, false);
					
					Map<String,Object> apcnMap = new LinkedHashMap<>();
					apcnMap.put("Avaliação", avaliacoaMap);
					apcnMap.put("Reconsideração", reconMap);
					
					parecerMap.put("Doutorado", apcnMap);
				}
			}
			
			if (getConteudo().isAvaliacaoPrograma()) {
				String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
				Phrase[][] valoresMestrado = null;
				
				valoresMestrado = new Phrase[][] {{SucupiraITextStyle.getTextoNegrito("Nota"), 
					SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaMestrado()) : "-"), 
					SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado()))}};
				
				Map<String, String> avaliacoaMap = Collections.singletonMap("Nota", (ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? String.valueOf(ficha.getParecerPrimeiroRelator().getNotaMestrado()) : "-"));
				Map<String, String> reconMap = Collections.singletonMap("Nota", (getValorNota(ficha.getReconsideracao().getParecerPrimeiroRelator().getNotaMestrado())));
					
				addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
				
				parecerMap.put("Avaliação", avaliacoaMap);
				parecerMap.put("Reconsideração", reconMap);
			}
			
			addTextoNegrito(JUSTIFICATICA_FASE_AVALIACAO);
			addTexto(ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? ficha.getParecerPrimeiroRelator().getTexto(): "-");
			parecerMap.put(JUSTIFICATICA_FASE_AVALIACAO, ValidatorUtil.isNotEmpty(ficha.getParecerPrimeiroRelator()) ? ficha.getParecerPrimeiroRelator().getTexto(): "-");
		
			addQuebraLinha();
			
			addTextoNegrito(JUSTIFICATIVA_FASE_RECONSIDERACAO);
			addTexto(ficha.getReconsideracao().getParecerPrimeiroRelator().getTexto());
			parecerMap.put(JUSTIFICATIVA_FASE_RECONSIDERACAO, ficha.getReconsideracao().getParecerPrimeiroRelator().getTexto());
			
			notaMap.put("Parecer do Primeiro Relator", parecerMap);
		}
		
		if (exibirParecerIntermediario && ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getParecerSegundoRelator())){
			addSubTituloTopico("Parecer do Segundo Relator");
			Map<String,Object> parecerMap = new LinkedHashMap<>();
			if(getConteudo().isAvaliacaoCursosNovos()){
			
				if(getConteudo().isPossuiMestrado()){
					addTituloTopico("Mestrado");
					
					addQuebraLinha();
					
					String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresMestrado = null;
					
					int i = 0;
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					if(isHabilitaNotaCTC){
						valoresMestrado = new Phrase[2][3];
						valoresMestrado[i++] = new Phrase[] {SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaMestrado()) : "-"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaMestrado()))};
						
						avaliacoaMap.put("Nota", ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaMestrado()) : "-");
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaMestrado()));
					} else {
						valoresMestrado = new Phrase[1][3];
					}
					valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? (ficha.getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO") : "-"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO")};
					
					avaliacoaMap.put("Aprovar", ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? (ficha.getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO") : "-");
					reconMap.put("Aprovar", ficha.getReconsideracao().getParecerSegundoRelator().isAprovacaoMestrado() ? "SIM" : "NÃO");
					
					addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
					
					Map<String,Object> apcnMap = new LinkedHashMap<>();
					apcnMap.put("Avaliação", avaliacoaMap);
					apcnMap.put("Reconsideração", reconMap);
					
					parecerMap.put("Mestrado", apcnMap);
				}
				
				if(getConteudo().isPossuiDoutorado()){
					addTituloTopico("Doutorado");
					addQuebraLinha();
					
					String[] indicesDoutorado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresDoutorado = null;
					
					int i = 0;
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					if(isHabilitaNotaCTC){
						valoresDoutorado = new Phrase[2][3];
						valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaDoutorado()) : "-"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaDoutorado()))};
						
						avaliacoaMap.put("Nota", ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaDoutorado()) : "-");
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaDoutorado()));
					} else {
						valoresDoutorado = new Phrase[1][3];
					}
					valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? (ficha.getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO") : "-"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO")};
					
					avaliacoaMap.put("Aprovar", ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? (ficha.getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO") : "-");
					reconMap.put("Aprovar", ficha.getReconsideracao().getParecerSegundoRelator().isAprovacaoDoutorado() ? "SIM" : "NÃO");
					
					addTextosTabular(indicesDoutorado, valoresDoutorado, new int[]{60,20,20}, false);
					
					Map<String,Object> apcnMap = new LinkedHashMap<>();
					apcnMap.put("Avaliação", avaliacoaMap);
					apcnMap.put("Reconsideração", reconMap);
					
					parecerMap.put("Doutorado", apcnMap);
				}
			}
			
			if (getConteudo().isAvaliacaoPrograma()) {
				String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
				Phrase[][] valoresMestrado = null;
				
				valoresMestrado = new Phrase[][] {{SucupiraITextStyle.getTextoNegrito("Nota"), 
					SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaMestrado()) : "-"), 
					SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaMestrado()))}};
				
				Map<String, String> avaliacoaMap = Collections.singletonMap("Nota", (ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? String.valueOf(ficha.getParecerSegundoRelator().getNotaMestrado()) : "-"));
				Map<String, String> reconMap = Collections.singletonMap("Nota", (getValorNota(ficha.getReconsideracao().getParecerSegundoRelator().getNotaMestrado())));
					
				addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
				
				parecerMap.put("Avaliação", avaliacoaMap);
				parecerMap.put("Reconsideração", reconMap);
			}
			
			addTextoNegrito(JUSTIFICATICA_FASE_AVALIACAO);
			addTexto(ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? ficha.getParecerSegundoRelator().getTexto(): "-");
			parecerMap.put(JUSTIFICATICA_FASE_AVALIACAO, ValidatorUtil.isNotEmpty(ficha.getParecerSegundoRelator()) ? ficha.getParecerSegundoRelator().getTexto(): "-");
			
			addQuebraLinha();
			
			addTextoNegrito(JUSTIFICATIVA_FASE_RECONSIDERACAO);
			addTexto(ficha.getReconsideracao().getParecerSegundoRelator().getTexto());
			parecerMap.put(JUSTIFICATIVA_FASE_RECONSIDERACAO, ficha.getReconsideracao().getParecerSegundoRelator().getTexto());
			
			notaMap.put("Parecer do Segundo Relator", parecerMap);
		}
		
		addSubTituloTopico("Parecer Final");
		Map<String,Object> parecerMap = new LinkedHashMap<>();
		if (getConteudo().isAvaliacaoCursosNovos()){
			if(getConteudo().isPossuiMestrado()){
				addTituloTopico("Mestrado");
				
				addQuebraLinha();
				
				String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
				Phrase[][] valoresMestrado = null;
				
				Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
				Map<String,Object> reconMap = new LinkedHashMap<>();
				int i = 0;
				if(isHabilitaNotaCTC){
					valoresMestrado = new Phrase[2][3];
					valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
							SucupiraITextStyle.getTexto(getValorNota(ficha.getNotaCtc())), 
							SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaMestradoCtc()))};
					
					avaliacoaMap.put("Nota", getValorNota(ficha.getNotaCtc()));
					reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaMestradoCtc()));
				} else {
					valoresMestrado = new Phrase[1][3];
				}
				
				avaliacoaMap.put("Aprovar", ficha.isAprovadaCtc() ? "SIM" : "NÃO");
				if (ficha.getReconsideracao().getJustificativaCtc() == null) {
					valoresMestrado[i++] = new Phrase[] { SucupiraITextStyle.getTextoNegrito("Aprovar"),
							SucupiraITextStyle.getTexto(ficha.isAprovadaCtc() ? "SIM" : "NÃO"),
							SucupiraITextStyle.getTexto("Sem Informação") };

					reconMap.put("Aprovar", "-");
				} else {
					valoresMestrado[i++] = new Phrase[] { SucupiraITextStyle.getTextoNegrito("Aprovar"),
							SucupiraITextStyle.getTexto(ficha.isAprovadaCtc() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaMestradoCtc() ? "SIM" : "NÃO") };
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaMestradoCtc() ? "SIM" : "NÃO");
				}

				addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
				
				Map<String,Object> apcnMap = new LinkedHashMap<>();
				apcnMap.put("Avaliação", avaliacoaMap);
				apcnMap.put("Reconsideração", reconMap);
				
				parecerMap.put("Mestrado", apcnMap);
			}
			
			if(getConteudo().isPossuiDoutorado()){
				addTituloTopico("Doutorado");
				addQuebraLinha();
				
				String[] indicesDoutorado = new String[]{"", "Avaliação", "Reconsideração"};
				Phrase[][] valoresDoutorado = null;
				
				Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
				Map<String,Object> reconMap = new LinkedHashMap<>();
				int i = 0;
				if(isHabilitaNotaCTC){
					valoresDoutorado = new Phrase[2][3];
					valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
							SucupiraITextStyle.getTexto(getValorNota(ficha.getNotaDoutoradoCtc())), 
							SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaDoutoradoCtc()))};
					
					avaliacoaMap.put("Nota", getValorNota(ficha.getNotaDoutoradoCtc()));
					reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaDoutoradoCtc()));
				} else {
					valoresDoutorado = new Phrase[1][3];
				}
				avaliacoaMap.put("Aprovar", ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO");
				if (ficha.getReconsideracao().getJustificativaCtc() == null) {
					valoresDoutorado[i++] = new Phrase[] { SucupiraITextStyle.getTextoNegrito("Aprovar"),
							SucupiraITextStyle.getTexto(ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO"),
							SucupiraITextStyle.getTexto("Sem Informação") };
					reconMap.put("Aprovar", "-");
				} else {
					valoresDoutorado[i++] = new Phrase[] { SucupiraITextStyle.getTextoNegrito("Aprovar"),
							SucupiraITextStyle.getTexto(ficha.isAprovadaDoutoradoCtc() ? "SIM" : "NÃO"),
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaDoutoradoCtc() ? "SIM" : "NÃO") };
					
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaDoutoradoCtc() ? "SIM" : "NÃO");
				}
				addTextosTabular(indicesDoutorado, valoresDoutorado, new int[]{60,20,20}, false);
				
				Map<String,Object> apcnMap = new LinkedHashMap<>();
				apcnMap.put("Avaliação", avaliacoaMap);
				apcnMap.put("Reconsideração", reconMap);
				
				parecerMap.put("Doutorado", apcnMap);
			}
		}
		
		if (getConteudo().isAvaliacaoPrograma()) {
			String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
			
			Phrase[] notaAvaliacao = new Phrase[] {SucupiraITextStyle.getTextoNegrito("Nota"), 
				SucupiraITextStyle.getTexto(getValorNota(ficha.getNotaCtc())), 
				SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaMestradoCtc()))};
			
			Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
			Map<String,Object> reconMap = new LinkedHashMap<>();
			
			avaliacoaMap.put("Nota", getValorNota(ficha.getNotaCtc()));
			reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaMestradoCtc()));
			
			Phrase[] desmembramentoAvaliacao = null;
			FichaAvaliacaoHelper helper = BeanUtil.getBean(FichaAvaliacaoHelper.class);
			if (helper.isExibiDesmembramentoCursoCTC(conteudo) || helper.isExibiDesmembramentoCursoReconsideracaoCTC(conteudo)) {				
				desmembramentoAvaliacao = new Phrase[]{SucupiraITextStyle.getTextoNegrito(DESCREDENCIAR_DOUTORADO),
						!helper.isExibiDesmembramentoCursoCTC(conteudo) ? SucupiraITextStyle.getTexto("-") : SucupiraITextStyle.getTexto(((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoCtc() ? "SIM" : "NÃO"), 
						!helper.isExibiDesmembramentoCursoReconsideracaoCTC(conteudo) ? SucupiraITextStyle.getTexto("-") : SucupiraITextStyle.getTexto(((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoReconsideracaoCtc() ? "SIM" : "NÃO")};
				
				avaliacoaMap.put(DESCREDENCIAR_DOUTORADO, !helper.isExibiDesmembramentoCursoCTC(conteudo) ? "-" : ((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoCtc() ? "SIM" : "NÃO");
				reconMap.put(DESCREDENCIAR_DOUTORADO, !helper.isExibiDesmembramentoCursoReconsideracaoCTC(conteudo) ? "-" : ((FichaAvaliacaoPrograma) conteudo).isDesmembramentoCursoReconsideracaoCtc() ? "SIM" : "NÃO");
			}
			
			Phrase[][] valoresAvaliacao = null;
			if (desmembramentoAvaliacao != null)
				valoresAvaliacao = new Phrase[][]{notaAvaliacao,desmembramentoAvaliacao};
			else
				valoresAvaliacao = new Phrase[][]{notaAvaliacao};
			
			addTextosTabular(indicesMestrado, valoresAvaliacao, new int[]{60,20,20}, false);
			
			parecerMap.put("Avaliação", avaliacoaMap);
			parecerMap.put("Reconsideração", reconMap);
		}
		
		addTextoNegrito("Justificativa");
		addTexto(ficha.getJustificativaCtc());
		parecerMap.put("Justificativa", ficha.getJustificativaCtc());
		
		addQuebraLinha();
		
		addTextoNegrito("Justificativa na Reconsideração");		
		addTexto(ficha.getReconsideracao().getJustificativaCtc());
		parecerMap.put("Justificativa na Reconsideração", ficha.getReconsideracao().getJustificativaCtc());
		
		notaMap.put("Parecer Final", parecerMap);
		
		map.put("Parecer do CTC sobre o mérito da proposta", notaMap);
	}

	private void secaoComplemento(FichaAvaliacaoPreenchida ficha) throws DocumentException {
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
	private void secaoNota(FichaAvaliacaoPreenchida ficha)
			throws DocumentException {
		if (getConteudo().isAvaliacaoCursosNovos())
			addSubTitulo("Parecer da comissão de área sobre o mérito da proposta");
		else if (getConteudo().isAvaliacaoMinterDinter())
			addSubTitulo("Parecer da comissão de área sobre o mérito do projeto");
		else if (getConteudo().isAvaliacaoPrograma())
			addSubTitulo("Parecer da comissão de área sobre o mérito do programa");
		else
			addSubTitulo("Parecer da comissão de área sobre o mérito");
		
		addQuebraLinha();
		
		if(getConteudo().isAvaliacaoCursosNovos() && ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao())) {
			String[] indices = new String[]{"Quesitos de Avaliação", "Peso", "Avaliação", "Avaliação Após Diligência", "Reconsideração"};
			String[][] valores = new String[ficha.getPreenchimentoQuesitos().size()][5];
			
			for(int i = 0 ; i < ficha.getPreenchimentoQuesitos().size() ; i++){
				valores[i] = new String[]{ficha.getPreenchimentoQuesitos().get(i).getQuesitoFicha().getNome(),
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()) : "-",
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao().getNome() : "-",
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissaoAposDiligencia()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissaoAposDiligencia().getNome() : "-",
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoReconsideracao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoReconsideracao().getNome() : "-"};
			}
			
			addTextosTabular(indices, valores, new int[]{50,10,15,15,15}, true);
			
		} else {
			String[] indices = new String[]{"Quesitos de Avaliação", "Peso", "Avaliação", "Reconsideração"};
			String[][] valores = new String[ficha.getPreenchimentoQuesitos().size()][4];
			
			for(int i = 0 ; i < ficha.getPreenchimentoQuesitos().size() ; i++){
				valores[i] = new String[]{ficha.getPreenchimentoQuesitos().get(i).getQuesitoFicha().getNome(),
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQuesitos().get(i).getQuesito().getPeso()) : "-",
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoComissao().getNome() : "-",
						ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQuesitos().get(i).getConceitoReconsideracao()) ? ficha.getPreenchimentoQuesitos().get(i).getConceitoReconsideracao().getNome() : "-"};
			}
			
			addTextosTabular(indices, valores, new int[]{50,10,20,20}, true);
			
		}
		
		addQuebraLinha();
		Map<String,Object> mapNota = new LinkedHashMap<>();
		if (getConteudo().isAvaliacaoCursosNovos()){
		
			if(getConteudo().isPossuiMestrado()){
				
				addTituloTopico("Mestrado");
				addQuebraLinha();
				
				if(ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao())) {
					String[] indicesMestrado = new String[]{"", "Avaliação", "Avaliação Após Diligência", "Reconsideração"};
					Phrase[][] valoresMestrado = null;
					
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> diligenciaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					int i = 0;
					if(ValidatorUtil.isNotEmpty(ficha.getNota()) || ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getNotaMestrado())){
						valoresMestrado = new Phrase[2][3];
						valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getNota())), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaMestrado()))};
						
						avaliacoaMap.put("Nota", getValorNota(ficha.getNota()));
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaMestrado()));
					} else {
						valoresMestrado = new Phrase[1][3];
					}
					valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ficha.isAprovada() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.isAprovadaAposDiligencia() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaMestrado() ? "SIM" : "NÃO")};
					
					addTextosTabular(indicesMestrado, valoresMestrado, new int[]{50,17,17,17}, false);
					
					avaliacoaMap.put("Aprovar", ficha.isAprovada() ? "SIM" : "NÃO");
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaMestrado() ? "SIM" : "NÃO");
					diligenciaMap.put("Aprovar", ficha.isAprovadaAposDiligencia() ? "SIM" : "NÃO");
					
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					parecerMap.put("Avaliação", avaliacoaMap);
					parecerMap.put("Avaliação Após Diligência", diligenciaMap);
					parecerMap.put("Reconsideração", reconMap);
					
					mapNota.put("Mestrado", parecerMap);
				} else {
					String[] indicesMestrado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresMestrado = null;
					
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					int i = 0;
					if(ValidatorUtil.isNotEmpty(ficha.getNota()) || ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getNotaMestrado())){
						valoresMestrado = new Phrase[2][3];
						valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getNota())), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaMestrado()))};
						
						avaliacoaMap.put("Nota", getValorNota(ficha.getNota()));
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaMestrado()));
					} else {
						valoresMestrado = new Phrase[1][3];
					}
					valoresMestrado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ficha.isAprovada() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaMestrado() ? "SIM" : "NÃO")};
					
					addTextosTabular(indicesMestrado, valoresMestrado, new int[]{60,20,20}, false);
					
					avaliacoaMap.put("Aprovar", ficha.isAprovada() ? "SIM" : "NÃO");
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaMestrado() ? "SIM" : "NÃO");
					
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					parecerMap.put("Avaliação", avaliacoaMap);
					parecerMap.put("Reconsideração", reconMap);
					
					mapNota.put("Mestrado", parecerMap);
				}
				
			}
			
			if(getConteudo().isPossuiDoutorado()){
				
				addTituloTopico("Doutorado");
				addQuebraLinha();
				
				if(ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao())) {
					String[] indicesDoutorado = new String[]{"", "Avaliação", "Avaliação Após Diligência", "Reconsideração"};
					Phrase[][] valoresDoutorado = null;
					
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> diligenciaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					int i = 0;
					if(ValidatorUtil.isNotEmpty(ficha.getNotaDoutorado()) || ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getNotaDoutorado())){
						valoresDoutorado = new Phrase[2][3];
						valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getNotaDoutorado())), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaDoutorado()))};
						
						avaliacoaMap.put("Nota", getValorNota(ficha.getNotaDoutorado()));
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaDoutorado()));
					} else {
						valoresDoutorado = new Phrase[1][3];
					}
					valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ficha.isAprovadaDoutorado() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.isAprovadaDoutoradoAposDiligencia() ? "SIM" : "NÃO"),
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaDoutorado() ? "SIM" : "NÃO")};
					
					addTextosTabular(indicesDoutorado, valoresDoutorado, new int[]{50,17,17,17}, false);
					
					avaliacoaMap.put("Aprovar", ficha.isAprovadaDoutorado() ? "SIM" : "NÃO");
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaDoutorado() ? "SIM" : "NÃO");
					diligenciaMap.put("Aprovar", ficha.isAprovadaDoutoradoAposDiligencia() ? "SIM" : "NÃO");
					
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					parecerMap.put("Avaliação", avaliacoaMap);
					parecerMap.put("Avaliação Após Diligência", diligenciaMap);
					parecerMap.put("Reconsideração", reconMap);
					
					mapNota.put("Doutorado", parecerMap);
				} else {
					String[] indicesDoutorado = new String[]{"", "Avaliação", "Reconsideração"};
					Phrase[][] valoresDoutorado = null;
					
					Map<String,Object> avaliacoaMap = new LinkedHashMap<>();
					Map<String,Object> reconMap = new LinkedHashMap<>();
					int i = 0;
					if(ValidatorUtil.isNotEmpty(ficha.getNotaDoutorado()) || ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getNotaDoutorado())){
						valoresDoutorado = new Phrase[2][3];
						valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getNotaDoutorado())), 
								SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaDoutorado()))};
						
						avaliacoaMap.put("Nota", getValorNota(ficha.getNotaDoutorado()));
						reconMap.put("Nota", getValorNota(ficha.getReconsideracao().getNotaDoutorado()));
					} else {
						valoresDoutorado = new Phrase[1][3];
					}
					valoresDoutorado[i++] = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Aprovar"), 
							SucupiraITextStyle.getTexto(ficha.isAprovadaDoutorado() ? "SIM" : "NÃO"), 
							SucupiraITextStyle.getTexto(ficha.getReconsideracao().isAprovadaDoutorado() ? "SIM" : "NÃO")};
					
					addTextosTabular(indicesDoutorado, valoresDoutorado, new int[]{60,20,20}, false);
					
					avaliacoaMap.put("Aprovar", ficha.isAprovadaDoutorado() ? "SIM" : "NÃO");
					reconMap.put("Aprovar", ficha.getReconsideracao().isAprovadaDoutorado() ? "SIM" : "NÃO");
					
					Map<String,Object> parecerMap = new LinkedHashMap<>();
					parecerMap.put("Avaliação", avaliacoaMap);
					parecerMap.put("Reconsideração", reconMap);
					
					mapNota.put("Doutorado", parecerMap);
				}
				
			}
			
		}
		
		if (getConteudo().isAvaliacaoPrograma()){
			String[] indices = new String[]{"", "Avaliação", "Reconsideração"};
			
			Phrase[] notaAvaliacao = new Phrase[]{SucupiraITextStyle.getTextoNegrito("Nota"), 
				SucupiraITextStyle.getTexto(getValorNota(ficha.getNota())), 
				SucupiraITextStyle.getTexto(getValorNota(ficha.getReconsideracao().getNotaMestrado()))};
			
			mapNota.put("Avaliação", Collections.singletonMap("Nota", getValorNota(ficha.getNota())));
			mapNota.put("Reconsideração", Collections.singletonMap("Nota", getValorNota(ficha.getReconsideracao().getNotaMestrado())));
			
			Phrase[] desmembramentoAvaliacao = null;

			Phrase[][] valoresAvaliacao = null;
			if (desmembramentoAvaliacao != null)
				valoresAvaliacao = new Phrase[][]{notaAvaliacao,desmembramentoAvaliacao};
			else
				valoresAvaliacao = new Phrase[][]{notaAvaliacao};
				
			addTextosTabular(indices, valoresAvaliacao, new int[]{60,20,20}, false);
			
		}
		
		if (getConteudo().isAvaliacaoMinterDinter()){
			String[] indices = new String[]{"Conceito", "", "Avaliação", "Reconsideração"};
			String[][] valores = new String[3][3];
			
			if(getConteudo().isPossuiMestrado()) { 
				valores[0] = new String[]{" ", " ", ficha.isAprovada() ? "Aprovado" : "Não aprovado",
						ficha.getReconsideracao().isAprovadaMestrado() ? "Aprovado" : "Não aprovado"};
				
				mapNota.put("Avaliação", ficha.isAprovada() ? "Aprovado" : "Não aprovado");
				mapNota.put("Reconsideração", ficha.getReconsideracao().isAprovadaMestrado() ? "Aprovado" : "Não aprovado");
			} else {
				valores[0] = new String[]{" ", " ", ficha.isAprovadaDoutorado() ? "Aprovado" : "Não aprovado",
						ficha.getReconsideracao().isAprovadaDoutorado() ? "Aprovado" : "Não aprovado"};
				
				mapNota.put("Avaliação", ficha.isAprovadaDoutorado() ? "Aprovado" : "Não aprovado");
				mapNota.put("Reconsideração", ficha.getReconsideracao().isAprovadaDoutorado() ? "Aprovado" : "Não aprovado");
			}
			
			
			addTextosTabular(indices, valores, new int[]{50,10,20,20}, true);
		}
		
		addQuebraLinha();
		addTextoNegrito("Justificativa");
		addTexto(ficha.getConceitoNota());
		
		mapNota.put("Justificativa", ficha.getConceitoNota());
		
		if(getConteudo().isAvaliacaoCursosNovos() && (ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao()))) {
			addQuebraLinha();
			addTextoNegrito(JUSTIFICATIVA_APOS_DILIGENCIA);
			addTexto(ficha.getConceitoNotaAposDiligencia());
			
			mapNota.put(JUSTIFICATIVA_APOS_DILIGENCIA, ficha.getConceitoNotaAposDiligencia());
		}
		
		addQuebraLinha();
		addTextoNegrito(JUSTIFICATIVA_NA_RECONSIDERACAO);
		addTexto(ficha.getReconsideracao().getJustificativa());
		
		mapNota.put(JUSTIFICATIVA_NA_RECONSIDERACAO, ficha.getReconsideracao().getJustificativa());
		
		if (getConteudo().isAvaliacaoCursosNovos())
			map.put("Parecer da comissão de área sobre o mérito da proposta",mapNota);
		else if (getConteudo().isAvaliacaoMinterDinter())
			map.put("Parecer da comissão de área sobre o mérito do projeto",mapNota);
		else if (getConteudo().isAvaliacaoPrograma())
			map.put("Parecer da comissão de área sobre o mérito do programa",mapNota);
		else
			map.put("Parecer da comissão de área sobre o mérito",mapNota);
		
		if (ValidatorUtil.isNotEmpty(ficha.getComissaoAvaliacao())) {
			addQuebraLinha();
			addTabela("Membros da Comissão de Avaliação", getIndicesComissao(), getConteudoComissao(ficha.getComissaoAvaliacao()));
		}
		
		if (ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getComissaoReconsideracao())) {
			addQuebraLinha();
			addTabela("Membros da Comissão de Reconsideração", getIndicesComissao(), getConteudoComissao(ficha.getReconsideracao().getComissaoReconsideracao()));
		}
	}

	private void secaoQuesitoExcelencia(FichaAvaliacaoPreenchida ficha)
			throws DocumentException {
		addSubTitulo("Quesitos de Excelência");
		
		List<Map<String, Object>> listQuesitos = new ArrayList<>();
		for(FichaPreenchidaQuesito q : ficha.getPreenchimentoQuesitosExcelencia()){
			Map<String, Object> mapQuesito = new LinkedHashMap<>();
			
			addTituloTopico(q.getQuesitoFicha().getNome());
			mapQuesito.put(TITULO, q.getQuesitoFicha().getNome());
			mapQuesito.put("Peso", String.valueOf(q.getQuesito().getPeso()));
			
			addQuebraLinha();
			
			List<Map<String, Object>> listItens = new ArrayList<>();
			String[] indices = new String[]{"Itens de Avaliação","Peso","Avaliação", "Reconsideração"};
			String[][] valores = new String[q.getPreenchimentoItens().size()][4];
			for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
				valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
						ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
						ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-",
						ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-"};
				
				Map<String, Object> mapItem = new LinkedHashMap<>();
				mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
				mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
				mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
				mapItem.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-");
				
				listItens.add(mapItem);
			}

			addTextosTabular(indices, valores, new int[]{50,10,20,20}, true);
			
			addQuebraLinha();
			
			addTextosTabular(new String[]{"","Avaliação","Reconsideração"}, 
					new Phrase[][]{
						{SucupiraITextStyle.getTextoNegrito("Conceito da Comissão".toUpperCase()),
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-"),
							SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-")}
					}, new int[]{66,16,18}, true);
			
			Map<String, String> mapConceito = new LinkedHashMap<>();
			mapConceito.put("Avaliação", ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
			mapConceito.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-");
			mapQuesito.put("Conceito da Comissão", mapConceito);
			
			addQuebraLinha();

			String apreciacao = "-";
			if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
				apreciacao = q.getApreciacao();
			}
			
			addTextoLabelConteudo("Apreciação",apreciacao);
			mapQuesito.put("Apreciação",apreciacao);
			
			addQuebraLinha();
			
			String apreciacaoRecon = "-";
			if(ValidatorUtil.isNotEmpty( q.getApreciacaoReconsideracao())) {
				apreciacaoRecon = q.getApreciacaoReconsideracao();
			}
			
			addTextoLabelConteudo("Apreciação Reconsideração",apreciacaoRecon);
			mapQuesito.put("Apreciação Reconsideração",apreciacaoRecon);
			
			mapQuesito.put("Itens de Avaliação", listItens);
			
			listQuesitos.add(mapQuesito);
			
			addQuebraLinha();
		}
		
		if (!map.containsKey(PARECER_DA_COMISSAO_DE_AREA))
			map.put(PARECER_DA_COMISSAO_DE_AREA, new LinkedHashMap<String,Object>());
			
		((Map<String,Object>) map.get(PARECER_DA_COMISSAO_DE_AREA)).put("Quesitos de Excelência", listQuesitos);
	}

	private void secaoQuesito(FichaAvaliacaoPreenchida ficha)
			throws DocumentException {
		addSubTitulo(PARECER_DA_COMISSAO_DE_AREA);
		
		List<AbstractDiligencia> listaDiligencias = ficha.getDiligenciasAvaliacao();
		boolean temDiligenciaRespondidaHomologada=false;
		if (ValidatorUtil.isNotEmpty(listaDiligencias)) {
			for (AbstractDiligencia diligencia : listaDiligencias) {
				if (diligencia.getDiligencia().getStatusDiligencia() == Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA) {
					temDiligenciaRespondidaHomologada = true;
				}
			}
		}
		
		List<Map<String, Object>> listQuesitos = new ArrayList<>();
		if(ValidatorUtil.isNotEmpty(ficha.getDiligenciasAvaliacao()) && temDiligenciaRespondidaHomologada) {
			for(FichaPreenchidaQuesito q : ficha.getPreenchimentoQuesitos()){
				Map<String, Object> mapQuesito = new LinkedHashMap<>();
				addTituloTopico(q.getQuesitoFicha().getNome());
				
				mapQuesito.put(TITULO, q.getQuesitoFicha().getNome());
				mapQuesito.put("Peso", String.valueOf(q.getQuesito().getPeso()));
				
				List<Map<String, Object>> listItens = new ArrayList<>();
				String[] indices = new String[]{"Itens de Avaliação","Peso","Avaliação", "Avaliação Após Diligência", "Reconsideração"};
				String[][] valores = new String[q.getPreenchimentoItens().size()][4];
				for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
					valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia()) ? q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia().getNome() : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-"};
					
					Map<String, Object> mapItem = new LinkedHashMap<>();
					mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
					mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
					mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
					mapItem.put("Avaliação Após Diligência", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia()) ? q.getPreenchimentoItens().get(i).getAvaliacaoAposDiligencia().getNome() : "-");
					mapItem.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-");
					
					listItens.add(mapItem);
				}
				
				addQuebraLinha();
				
				addTextosTabular(indices, valores, new int[]{58,8,11,11,11}, true);
				
				addQuebraLinha();
				
				addTextosTabular(new String[]{"", "Avaliação","Avaliação Após Diligência","Reconsideração"}, 
						new Phrase[][]{
							{SucupiraITextStyle.getTextoNegrito("Conceito da Comissão".toUpperCase()),
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-"),
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoComissaoAposDiligencia()) ? q.getConceitoComissaoAposDiligencia().getNome() : "-"),
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-")}
						}, new int[]{50,16,16,16}, true);
				
				Map<String, String> mapConceito = new LinkedHashMap<>();
				mapConceito.put("Avaliação", ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				mapConceito.put("Avaliação Após Diligência", ValidatorUtil.isNotEmpty(q.getConceitoComissaoAposDiligencia()) ? q.getConceitoComissaoAposDiligencia().getNome() : "-");
				mapConceito.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-");
				mapQuesito.put("Conceito da Comissão", mapConceito);
				
				addQuebraLinha();
				
				String apreciacao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
					apreciacao = q.getApreciacao();
				}
				
				addTextoNegrito("Justificativa");
				addTexto(apreciacao, 5);
				
				mapQuesito.put("Justificativa",apreciacao);
				
				if(ValidatorUtil.isNotEmpty(q.getApreciacaoAposDiligencia())) {
					addQuebraLinha();
					addTextoNegrito(JUSTIFICATIVA_APOS_DILIGENCIA);
					addTexto(q.getApreciacaoAposDiligencia(), 5);
					
					mapQuesito.put(JUSTIFICATIVA_APOS_DILIGENCIA,q.getApreciacaoAposDiligencia());
				}
				
				addQuebraLinha();
				
				String apreciacaoReconsideracao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacaoReconsideracao())) {
					apreciacaoReconsideracao = q.getApreciacaoReconsideracao();
				}
				
				addTextoNegrito(JUSTIFICATIVA_RECONSIDERACAO);
				addTexto(apreciacaoReconsideracao, 5);
				mapQuesito.put(JUSTIFICATIVA_RECONSIDERACAO,apreciacaoReconsideracao);
				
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
				
				List<Map<String, Object>> listItens = new ArrayList<>();
				String[] indices = new String[]{"Itens de Avaliação","Peso","Avaliação","Reconsideração"};
				String[][] valores = new String[q.getPreenchimentoItens().size()][4];
				for(int i = 0 ; i < q.getPreenchimentoItens().size() ; i++){
					valores[i] = new String[]{q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome(),
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-",
							ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-"};
					
					Map<String, Object> mapItem = new LinkedHashMap<>();
					mapItem.put(TITULO, q.getPreenchimentoItens().get(i).getItemQuesitoFicha().getNome());
					mapItem.put("Peso", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) ? String.valueOf(q.getPreenchimentoItens().get(i).getItemQuesito().getPeso()) : "-");
					mapItem.put("Avaliação", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacao()) ? q.getPreenchimentoItens().get(i).getAvaliacao().getNome() : "-");
					mapItem.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao()) ? q.getPreenchimentoItens().get(i).getAvaliacaoReconsideracao().getNome() : "-");
					
					listItens.add(mapItem);
				}
				
				addQuebraLinha();
				
				addTextosTabular(indices, valores, new int[]{58,8,16,18}, true);
				
				addQuebraLinha();
				
				addTextosTabular(new String[]{"","Avaliação","Reconsideração"}, 
						new Phrase[][]{
							{SucupiraITextStyle.getTextoNegrito("Conceito da Comissão".toUpperCase()),
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-"),
								SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-")}
						}, new int[]{66,16,18}, true);
				
				Map<String, String> mapConceito = new LinkedHashMap<>();
				mapConceito.put("Avaliação", ValidatorUtil.isNotEmpty(q.getConceitoComissao()) ? q.getConceitoComissao().getNome() : "-");
				mapConceito.put("Reconsideração", ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao()) ? q.getConceitoReconsideracao().getNome() : "-");
				mapQuesito.put("Conceito da Comissão", mapConceito);
				
				addQuebraLinha();
				
				String apreciacao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacao())) {
					apreciacao = q.getApreciacao();
				}
				
				addTextoNegrito("Justificativa");
				addTexto(apreciacao, 5);
				
				mapQuesito.put("Justificativa",apreciacao);
				
				addQuebraLinha();
				
				String apreciacaoReconsideracao = "-";
				if(ValidatorUtil.isNotEmpty( q.getApreciacaoReconsideracao())) {
					apreciacaoReconsideracao = q.getApreciacaoReconsideracao();
				}
				
				addTextoNegrito(JUSTIFICATIVA_RECONSIDERACAO);
				addTexto(apreciacaoReconsideracao, 5);
				
				mapQuesito.put(JUSTIFICATIVA_RECONSIDERACAO,apreciacaoReconsideracao);
				
				mapQuesito.put("Itens de Avaliação", listItens);
				
				listQuesitos.add(mapQuesito);
				
				addQuebraLinha();
			}
		}
		
		if (!map.containsKey(PARECER_DA_COMISSAO_DE_AREA))
			map.put(PARECER_DA_COMISSAO_DE_AREA, new LinkedHashMap<String,Object>());
		
		((Map<String,Object>) map.get(PARECER_DA_COMISSAO_DE_AREA)).put("Quesitos de Avaliação", listQuesitos);
	}
	
	private void secaoQualidadeDados(FichaAvaliacaoPreenchida ficha) throws DocumentException {
		addSubTitulo("Qualidade dos Dados");
		
		Map<String, Object> mapQualidade = new LinkedHashMap<>();
		
		List<Map<String,Object>> listQuesitos = new ArrayList<>();
		String[] indices = new String[]{"Quesitos de Avaliação", "Peso", "Avaliação", "Reconsideração"};
		String[][] valores = new String[ficha.getPreenchimentoQualidade().size()][4];
		for(int i = 0 ; i < ficha.getPreenchimentoQualidade().size() ; i++){
			valores[i] = new String[]{ficha.getPreenchimentoQualidade().get(i).getQuesitoFicha().getNome(),
								   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) : "-",
								   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome() : "-",
								   ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoReconsideracao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoReconsideracao().getNome() : "-"};
			
			Map<String, Object> mapQuesito = new LinkedHashMap<>();
			mapQuesito.put(TITULO, ficha.getPreenchimentoQualidade().get(i).getQuesitoFicha().getNome());
			mapQuesito.put("Peso", ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) ? String.valueOf(ficha.getPreenchimentoQualidade().get(i).getQuesito().getPeso()) : "-");
			mapQuesito.put("Avaliação", ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoComissao().getNome() : "-");
			mapQuesito.put("Reconsideração", ValidatorUtil.isNotEmpty(ficha.getPreenchimentoQualidade().get(i).getConceitoReconsideracao().getNome()) ? ficha.getPreenchimentoQualidade().get(i).getConceitoReconsideracao().getNome() : "-");
			listQuesitos.add(mapQuesito);
		}
		
		addQuebraLinha();

		addTextosTabular(indices, valores, new int[]{50,10,20,20}, true);
		
		mapQualidade.put("Quesitos de Avaliação", listQuesitos);
		
		addQuebraLinha();
		
		addTextosTabular(new String[]{"", "Avaliação", "Reconsideração"}, 
			new Phrase[][] {
				{ SucupiraITextStyle.getTextoNegrito("Conceito da Comissão".toUpperCase()),
					SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getConceitoQualidade()) ? ficha.getConceitoQualidade().getNome() : "-"),
					SucupiraITextStyle.getTexto(ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getConceitoQualidade()) ? ficha.getReconsideracao().getConceitoQualidade().getNome() : "-")}
			}, new int[]{66,16,18}, true);
		
		Map<String, String> mapConceito = new LinkedHashMap<>();
		mapConceito.put("Avaliação", ValidatorUtil.isNotEmpty(ficha.getConceitoQualidade()) ? ficha.getConceitoQualidade().getNome() : "-");
		mapConceito.put("Reconsideração", ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getConceitoQualidade()) ? ficha.getReconsideracao().getConceitoQualidade().getNome() : "-");
		mapQualidade.put("Conceito da Comissão", mapConceito);
		
		
		addQuebraLinha();
		
		String apreciacao = "-";
		if (ValidatorUtil.isNotEmpty(ficha.getQualidadeDados()))
			apreciacao = ficha.getQualidadeDados();
		addTextoNegrito("Apreciação da Avaliação");
		addTexto(apreciacao, 5);
		
		mapQualidade.put("Apreciação da Avaliação",apreciacao);
		
		addQuebraLinha();
		
		String apreciacaoReconsideracao = "-";
		if (ValidatorUtil.isNotEmpty(ficha.getReconsideracao().getQualidadeDados()))
			apreciacaoReconsideracao = ficha.getReconsideracao().getQualidadeDados();
		addTextoNegrito("Apreciação da Reconsideração");
		addTexto(apreciacaoReconsideracao, 5);
		
		mapQualidade.put("Apreciação da Reconsideração",apreciacaoReconsideracao);
		
		addQuebraLinha();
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
