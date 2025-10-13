package br.gov.capes.sucupira.avaliacao.analise_ficha.relatorio;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseDto;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;

public class RelatorioRunner implements Callable<List<ResultadoAnaliseDto>> {

	@Inject
	protected BoundRequestContext context;

	@Inject
	private FichaAvaliacaoPreenchidaDao dao;

	private long tipoAvaliacaoId;
	
	private long periodoAvaliacaoId;
	
	private long areaAvaliacaoId;
	
	private long areaBasicaId;
	
	private List<Long> situacaoId;
	
	private long modalidadeId;

	@Override
	public List<ResultadoAnaliseDto> call() throws Exception {
		HashMap<String, Object> map = new HashMap<String, Object>();
		try{
			context.associate(map);
			context.activate();
			
			List<ResultadoAnaliseDto> resultados = dao.findResultadoAnalise(tipoAvaliacaoId, 
					periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId, 0);
			
			List<FichaAvaliacaoPreenchida> preenchimentos = dao.findPreenchimentos(tipoAvaliacaoId, 
					periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId);
			
			List<FichaAvaliacaoPreenchida> qualidades = dao.findQualidadeDados(tipoAvaliacaoId, 
					periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId);
			
			List<FichaAvaliacaoPreenchida> quesitos = dao.findQuesitos(tipoAvaliacaoId, 
					periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId);
			
			List<FichaAvaliacaoPreenchida> metadados = dao.findComplementos(tipoAvaliacaoId, 
					periodoAvaliacaoId, areaAvaliacaoId, areaBasicaId, situacaoId, modalidadeId);
			
			List<ItemGrupoConceito> conceitos = dao.findConceitos();
			
			if (ValidatorUtil.isEmpty(preenchimentos))
				return resultados;
			
			for (ResultadoAnaliseDto dto : resultados) {
				
				int indexPreenchimento = preenchimentos.indexOf(dto.getFicha().getPreenchimentoFicha());
				if (indexPreenchimento == -1)
					continue;
				
				FichaAvaliacaoPreenchida preenchimento = preenchimentos.get(indexPreenchimento);
				dto.getFicha().getPreenchimentoFicha().setNota(preenchimento.getNota());
				dto.getFicha().getPreenchimentoFicha().setNotaDoutorado(preenchimento.getNotaDoutorado());
				dto.getFicha().getPreenchimentoFicha().setNotaCtc(preenchimento.getNotaCtc());
				dto.getFicha().getPreenchimentoFicha().setNotaDoutoradoCtc(preenchimento.getNotaDoutoradoCtc());
				dto.getFicha().getPreenchimentoFicha().setConceitoNota(preenchimento.getConceitoNota());
				dto.getFicha().getPreenchimentoFicha().setJustificativaCtc(preenchimento.getJustificativaCtc());
				
				if (ParecerCtcHelper.isConjuntoPareceres(preenchimento.getJustificativaCtc()))
					dto.getFicha().getPreenchimentoFicha().setJustificativaCtc(ParecerCtcHelper.getParecerFinal(preenchimento.getJustificativaCtc()).getTexto());
				
				
				if (dto.getFicha().getPreenchimentoFicha().getReconsideracao() != null) {
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setNotaMestrado(preenchimento.getReconsideracao().getNotaMestrado());
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setNotaDoutorado(preenchimento.getReconsideracao().getNotaDoutorado());
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setNotaMestradoCtc(preenchimento.getReconsideracao().getNotaMestradoCtc());
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setNotaDoutoradoCtc(preenchimento.getReconsideracao().getNotaDoutoradoCtc());
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setJustificativa(preenchimento.getReconsideracao().getJustificativa());
					dto.getFicha().getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(preenchimento.getReconsideracao().getJustificativaCtc());
					
					if (ParecerCtcHelper.isConjuntoPareceres(preenchimento.getReconsideracao().getJustificativaCtc()))
						dto.getFicha().getPreenchimentoFicha().getReconsideracao().setJustificativaCtc(ParecerCtcHelper.getParecerFinal(preenchimento.getReconsideracao().getJustificativaCtc()).getTexto());
				}
				
				int indexQualidade = qualidades.indexOf(dto.getFicha().getPreenchimentoFicha());
				if (indexQualidade != -1) {
					FichaAvaliacaoPreenchida qualidade = qualidades.get(indexQualidade);
					if (ValidatorUtil.isNotEmpty(qualidade.getConceitoQualidade())) {
						qualidade.setConceitoQualidade(getConceito(conceitos,qualidade.getConceitoQualidade()));
					}
					
					if (qualidade.getReconsideracao() != null && ValidatorUtil.isNotEmpty(qualidade.getReconsideracao().getConceitoQualidade())) {
						qualidade.getReconsideracao().setConceitoQualidade(getConceito(conceitos,qualidade.getReconsideracao().getConceitoQualidade()));
					}
					for (FichaPreenchidaQualidade q : qualidade.getPreenchimentoQualidade()) {
						
						if (ValidatorUtil.isNotEmpty(q.getConceitoComissao())) {
							q.setConceitoComissao(getConceito(conceitos,q.getConceitoComissao()));
						}
						
						if (ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao())) {
							q.setConceitoComissao(getConceito(conceitos,q.getConceitoReconsideracao()));
						}
					}
					
					dto.getFicha().getPreenchimentoFicha().setConceitoQualidade(qualidade.getConceitoQualidade());
					dto.getFicha().getPreenchimentoFicha().setQualidadeDados(qualidade.getQualidadeDados());
					dto.getFicha().getPreenchimentoFicha().setPreenchimentoQualidade(qualidade.getPreenchimentoQualidade());
					
					if (qualidade.getReconsideracao() != null) {
						dto.getFicha().getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(qualidade.getReconsideracao().getConceitoQualidade());
						dto.getFicha().getPreenchimentoFicha().getReconsideracao().setQualidadeDados(qualidade.getReconsideracao().getQualidadeDados());
					}
				}
				
				if (ValidatorUtil.isNotEmpty(quesitos)) {
					
					int indexQuesito = quesitos.indexOf(dto.getFicha().getPreenchimentoFicha());
					if (indexQuesito != -1) {
						FichaAvaliacaoPreenchida quesito = quesitos.get(indexQuesito);
						for (FichaPreenchidaQuesito q : quesito.getPreenchimentoQuesitos()) {
							
							if (ValidatorUtil.isNotEmpty(q.getConceitoComissao())) {
								q.setConceitoComissao(getConceito(conceitos,q.getConceitoComissao()));
							}
							
							if (ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao())) {
								q.setConceitoReconsideracao(getConceito(conceitos,q.getConceitoReconsideracao()));
							}
							
							if (ValidatorUtil.isNotEmpty(q.getPreenchimentoItens())) {						
								for (FichaPreencItemQuesito i : q.getPreenchimentoItens()) {
									
									if (ValidatorUtil.isNotEmpty(i.getAvaliacao())) {
										i.setAvaliacao(getConceito(conceitos,i.getAvaliacao()));
									}
									
									if (ValidatorUtil.isNotEmpty(i.getAvaliacaoReconsideracao())) {
										i.setAvaliacaoReconsideracao(getConceito(conceitos,i.getAvaliacaoReconsideracao()));
									}
								}
							}
						}
						
						for (FichaPreenchidaQuesito q : quesito.getPreenchimentoQuesitosExcelencia()) {
							
							if (ValidatorUtil.isNotEmpty(q.getConceitoComissao())) {
								q.setConceitoComissao(getConceito(conceitos,q.getConceitoComissao()));
							}
							
							if (ValidatorUtil.isNotEmpty(q.getConceitoReconsideracao())) {
								q.setConceitoReconsideracao(getConceito(conceitos,q.getConceitoReconsideracao()));
							}
							
							if (ValidatorUtil.isNotEmpty(q.getPreenchimentoItens())) {						
								for (FichaPreencItemQuesito i : q.getPreenchimentoItens()) {
									
									if (ValidatorUtil.isNotEmpty(i.getAvaliacao())) {
										i.setAvaliacao(getConceito(conceitos,i.getAvaliacao()));
									}
									
									if (ValidatorUtil.isNotEmpty(i.getAvaliacaoReconsideracao())) {
										i.setAvaliacaoReconsideracao(getConceito(conceitos,i.getAvaliacaoReconsideracao()));
									}
								}
							}
						}
						
						dto.getFicha().getPreenchimentoFicha().setPreenchimentoQuesitos(quesito.getPreenchimentoQuesitos());
						dto.getFicha().getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(quesito.getPreenchimentoQuesitosExcelencia());
					}
				}
				
				if (ValidatorUtil.isNotEmpty(metadados)) {
					
					int indexMetadado = metadados.indexOf(dto.getFicha().getPreenchimentoFicha());
					if (indexMetadado != -1) {						
						FichaAvaliacaoPreenchida metadado = metadados.get(indexMetadado);
						dto.getFicha().getPreenchimentoFicha().setConteudoMetadados(metadado.getConteudoMetadados());
					}
				}
				
			}
			
			return resultados;
		}catch (Exception e) {
			e.printStackTrace();
			return null;
		}finally{
			context.invalidate();
			context.deactivate();
			context.dissociate(map);
		}
	}

	private ItemGrupoConceito getConceito(List<ItemGrupoConceito> conceitos, ItemGrupoConceito conceito) {
		if (ValidatorUtil.isEmpty(conceitos) || ValidatorUtil.isEmpty(conceito))
			return null;
		
		int index = conceitos.indexOf(conceito);
		return index != -1 ? conceitos.get(index) : null;
	}
	
	public long getTipoAvaliacaoId() {
		return tipoAvaliacaoId;
	}

	public void setTipoAvaliacaoId(long tipoAvaliacaoId) {
		this.tipoAvaliacaoId = tipoAvaliacaoId;
	}

	public long getPeriodoAvaliacaoId() {
		return periodoAvaliacaoId;
	}

	public void setPeriodoAvaliacaoId(long periodoAvaliacaoId) {
		this.periodoAvaliacaoId = periodoAvaliacaoId;
	}

	public long getAreaAvaliacaoId() {
		return areaAvaliacaoId;
	}

	public void setAreaAvaliacaoId(long areaAvaliacaoId) {
		this.areaAvaliacaoId = areaAvaliacaoId;
	}

	public long getAreaBasicaId() {
		return areaBasicaId;
	}

	public void setAreaBasicaId(long areaBasicaId) {
		this.areaBasicaId = areaBasicaId;
	}

	public List<Long> getSituacaoId() {
		return situacaoId;
	}

	public void setSituacaoId(List<Long> situacaoId) {
		this.situacaoId = situacaoId;
	}

	public long getModalidadeId() {
		return modalidadeId;
	}

	public void setModalidadeId(long modalidadeId) {
		this.modalidadeId = modalidadeId;
	}
	
}
