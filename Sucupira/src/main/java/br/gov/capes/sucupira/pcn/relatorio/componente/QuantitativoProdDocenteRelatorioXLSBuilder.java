package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.ArrayUtils;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Entidade responsável pela criação de relatório de quantitativo de produções relacionadas
 * ao Docente no formato XLS
 * 
 * @author Taeko Elias
 *
 */
public class QuantitativoProdDocenteRelatorioXLSBuilder extends AbstractXlsReportBuilder<PropostaDocente> {

	private Map<TipoProducaoAdapter, List<SubtipoProducao>> mapaSubTipos;
	
	private List<PropostaDocente> conteudo;
	
	/** Representa a quantidade de produções */
	private Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param qntProducaoReal
	 */
	public QuantitativoProdDocenteRelatorioXLSBuilder(List<PropostaDocente> conteudo, Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal,
			Map<TipoProducaoAdapter, List<SubtipoProducao>> mapaSubTipos) {
		this.conteudo = conteudo;
		this.qntProducaoReal = qntProducaoReal;
		this.mapaSubTipos = mapaSubTipos;
	}

	@Override
	public void buildHeader() {
		addCustomHeader(indicesTabela());
		
	}

	private CabecalhoTabela[] indicesTabela(){
		CabecalhoTabela[] indices = new CabecalhoTabela[6];
		
		int i = 0;
		
		indices[i++] = new CabecalhoTabela("Nome");

		indices[i++] = new CabecalhoTabela("Categoria");
		
		indices[i++] = new CabecalhoTabela("Total",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Geral"),
					new CabecalhoTabela("Recente")});
		
		for (Entry<TipoProducaoAdapter, List<SubtipoProducao>> pares : mapaSubTipos.entrySet()){
			
			indices[i] = new CabecalhoTabela(pares.getKey().getNome());
			indices[i].setFilhos(new CabecalhoTabela[pares.getValue().size()+1]);
			int j = 0;
			
			for (SubtipoProducao subTipo : pares.getValue()){
				indices[i].getFilhos()[j++] = new CabecalhoTabela(subTipo.getNome(), 
						new CabecalhoTabela[]{new CabecalhoTabela("Geral"), new CabecalhoTabela("Recente")});
				
			}
			
			indices[i].getFilhos()[j] = new CabecalhoTabela("Total", 
					new CabecalhoTabela[]{new CabecalhoTabela("Geral"), new CabecalhoTabela("Recente")});
			
			i++;
		}
		
		return indices;
	}
	
	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		buildRows(conteudo);
	}

	@Override
	public void buildRow(PropostaDocente obj) {
		
		String nome = obj.getPessoa().getNome();
		String categoria = obj.getCategoria().getDenominacao();
		Map<Long,Long> qnt = getMapaSubtipoProducoes();
		Long total = 0L;
		if(ValidatorUtil.isNotEmpty(obj.getProducoesComplementares())){
			for (PropostaQuantProducaoDocente qntProd : obj.getProducoesComplementares()){
				if (qnt.containsKey(qntProd.getSubtipo().getId())){
					qnt.put(qntProd.getSubtipo().getId(), qntProd.getQtdProducoes() + qnt.get(qntProd.getSubtipo().getId()));
				}else {
					if (qntProd.getSubtipo().getTipo().isBibliografica()){
						qnt.put(SubtipoProducao.OUTRO_BIBLIO, qnt.get(SubtipoProducao.OUTRO_BIBLIO)+qntProd.getQtdProducoes());
					} else if (qntProd.getSubtipo().getTipo().isTecnica()){
						qnt.put(SubtipoProducao.OUTRO_TEC, qnt.get(SubtipoProducao.OUTRO_TEC)+qntProd.getQtdProducoes());
					} else {
						qnt.put(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL, qnt.get(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL)+qntProd.getQtdProducoes());
					}
				}
				total += qntProd.getQtdProducoes();
			}
			Map<Long,Long> qntReal = getQntReal(obj.getId());
			
			Object[] linha = new Object[]{nome,categoria,total,getTotalQntReal(obj.getId())};

			for (Entry<TipoProducaoAdapter, List<SubtipoProducao>> pares : mapaSubTipos.entrySet()){
				
				int i = 0;
				Object[] complLinha = new Object[(pares.getValue().size()+1)*2];
				for (SubtipoProducao subTipo : pares.getValue()){
					complLinha[i++] = qnt.get(subTipo.getId());
					complLinha[i++] = qntReal.get(subTipo.getId());
				}
				complLinha[i++] = getTotalByTipo(obj.getProducoesComplementares(),pares.getKey().getId());
				complLinha[i] = getTotalByTipo(qntProducaoReal.get(obj.getId()),pares.getKey().getId());
				
				linha = ArrayUtils.addAll(linha, complLinha);
			}
			
			addRow(linha);
			
		} else {
			
			Object[] linha = new Object[]{nome,categoria,0,0};

			int i = 0;
			for (Entry<TipoProducaoAdapter, List<SubtipoProducao>> pares : mapaSubTipos.entrySet()){
				
				Object[] complLinha = new Object[(pares.getValue().size()+1)*2];
				for (SubtipoProducao subTipo : pares.getValue()){
					complLinha[i++] = 0;
					complLinha[i++] = 0;
				}
				complLinha[i++] = 0;
				complLinha[i] = 0;
				
				linha = ArrayUtils.addAll(linha, complLinha);
			}
			
			addRow(linha);
		}
		
	}

	
	/**
	 * Responsável em recuperar o número de produções
	 * 
	 * @param idDocente
	 * @return
	 */
	private Map<Long, Long> getQntReal(Long idDocente){
		
		Map<Long, Long> qnt = getMapaSubtipoProducoes();
		
		if (qntProducaoReal.containsKey(idDocente)){
			for (PropostaQuantProducaoDocente qntProd : qntProducaoReal.get(idDocente)){
				if (qnt.containsKey(qntProd.getSubtipo().getId())){
					qnt.put(qntProd.getSubtipo().getId(), qntProd.getQtdProducoes() + qnt.get(qntProd.getSubtipo().getId()));
				}else {
					if (qntProd.getSubtipo().getTipo().isBibliografica()){
						qnt.put(SubtipoProducao.OUTRO_BIBLIO, qnt.get(SubtipoProducao.OUTRO_BIBLIO)+qntProd.getQtdProducoes());
					} else if (qntProd.getSubtipo().getTipo().isTecnica()){
						qnt.put(SubtipoProducao.OUTRO_TEC, qnt.get(SubtipoProducao.OUTRO_TEC)+qntProd.getQtdProducoes());
					} else {
						qnt.put(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL, qnt.get(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL)+qntProd.getQtdProducoes());
					}
				}
			}
		}
		return qnt;
	}
	
	/**
	 * Retorna o número total de produções
	 * 
	 * @param idDocente
	 * @return
	 */
	private Long getTotalQntReal(Long idDocente){
		
		Long result = 0L;
		if(qntProducaoReal.containsKey(idDocente)){
			for (PropostaQuantProducaoDocente qnt : qntProducaoReal.get(idDocente)){

				result += qnt.getQtdProducoes();
					
			}
		}
		
		return result;
	}
	
	/**
	 * Retorna o número total de produções pelo tipo das produções passados como parâmetro
	 * 
	 * @param qntProd
	 * @param idTipo
	 * @return
	 */
	private Long getTotalByTipo(List<PropostaQuantProducaoDocente> qntProd, Long idTipo){
		Long result = 0L;
		if(qntProd != null){
			for (PropostaQuantProducaoDocente qnt : qntProd){
				if(qnt.getSubtipo().getTipo().getId() == idTipo)
					result += qnt.getQtdProducoes();
			}
		}
		return result;
	}
	
	/**
	 * Retorna o número dos sub tipos de produções
	 * 
	 * @return
	 */
	private Map<Long, Long> getMapaSubtipoProducoes(){
		Map<Long,Long> qnt = new HashMap<Long,Long>();
		
		for (Entry<TipoProducaoAdapter, List<SubtipoProducao>> pares : mapaSubTipos.entrySet()){
			
			for (SubtipoProducao subTipo : pares.getValue()){
				qnt.put(subTipo.getId(),0L);
			}
		}
		
		return qnt;
	}

}
