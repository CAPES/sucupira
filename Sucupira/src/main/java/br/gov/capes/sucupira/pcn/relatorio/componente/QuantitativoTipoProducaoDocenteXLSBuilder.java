package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.ArrayUtils;

import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Entidade responsável pela criação do relatório de quantitativosde de produção 
 * por tipo de produção referente ao Docente no formato xls 
 * 
 * @author Taeko Elias
 *
 */
public class QuantitativoTipoProducaoDocenteXLSBuilder extends AbstractXlsReportBuilder<PropostaDocente> {

	private List<PropostaDocente> conteudo;
	
	/** Representa as propostas de produção */
	private Map<Long, Map<PropostaProducao,Long>> producoes;
	
	private Pair<TipoProducao, List<SubtipoProducao>> mapaSubTipos;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param producoes
	 */
	public QuantitativoTipoProducaoDocenteXLSBuilder(List<PropostaDocente> conteudo, Map<Long, Map<PropostaProducao,Long>> producoes, 
			Pair<TipoProducao, List<SubtipoProducao>> mapaSubTipos) {
		this.conteudo = conteudo;
		this.producoes = producoes;
		this.mapaSubTipos = mapaSubTipos;
	}

	private CabecalhoTabela[] indicesTabela(){
		CabecalhoTabela[] indices = new CabecalhoTabela[4];
		
		int i = 0;
		
		indices[i++] = new CabecalhoTabela("Nome");

		indices[i++] = new CabecalhoTabela("Categoria");
		
		indices[i++] = new CabecalhoTabela("Total",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Geral"),
					new CabecalhoTabela("Recente")});
		indices[i] = new CabecalhoTabela(mapaSubTipos.getFirst().getNome());
		indices[i].setFilhos(new CabecalhoTabela[mapaSubTipos.getSecond().size()]);
		
		int j = 0;
		for (SubtipoProducao subTipo : mapaSubTipos.getSecond()){
			indices[i].getFilhos()[j++] = new CabecalhoTabela(subTipo.getNome(), 
					new CabecalhoTabela[]{new CabecalhoTabela("Geral"), new CabecalhoTabela("Recente")});
		}
		
		return indices;
	}

	@Override
	public void buildHeader() {
		addCustomHeader(indicesTabela());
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
				if (qntProd.getSubtipo().getTipo().equals(mapaSubTipos.getFirst())){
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
			}
			Map<Long,Long> qntReal = getQntReal(obj.getId());
			
			Object[] linha = new Object[]{nome,categoria,total,getTotalQntReal(obj.getId())};

			Object[] complLinha = new Object[(mapaSubTipos.getSecond().size())*2];
			int i = 0;
			for (SubtipoProducao subTipo : mapaSubTipos.getSecond()){
				complLinha[i++] = qnt.get(subTipo.getId());
				complLinha[i++] = qntReal.get(subTipo.getId());
				
			}
			linha = ArrayUtils.addAll(linha, complLinha);
			
			addRow(linha);
			
		} else {
			
			Object[] linha = new Object[]{nome,categoria,0,0};

			Object[] complLinha = new Object[(mapaSubTipos.getSecond().size())*2];
			int i = 0;
			for (SubtipoProducao subTipo : mapaSubTipos.getSecond()){
				complLinha[i++] = 0;
				complLinha[i++] = 0;
			}
			linha = ArrayUtils.addAll(linha, complLinha);
			
			addRow(linha);
		}
		
	}


	/**
	 * Retorna o número de produções bibliográficas
	 * 
	 * @param idDocente
	 * @return
	 */
	private Map<Long, Long> getQntReal(Long idDocente){
		
		Map<Long, Long> qnt = getMapaSubtipoProducoes();
		
		if (producoes.containsKey(idDocente)){
			Map<PropostaProducao, Long> p = producoes.get(idDocente);
			for (PropostaProducao qntProd : p.keySet()){
				
				if (qnt.containsKey(qntProd.getSubtipo().getId())){
					qnt.put(qntProd.getSubtipo().getId(), p.get(qntProd) + qnt.get(qntProd.getSubtipo().getId()));
				}else {
					if (qntProd.getSubtipo().getTipo().isBibliografica()){
						qnt.put(SubtipoProducao.OUTRO_BIBLIO, qnt.get(SubtipoProducao.OUTRO_BIBLIO)+p.get(qntProd));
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
		if(producoes.containsKey(idDocente)){
			Map<PropostaProducao, Long> p = producoes.get(idDocente);
			for (PropostaProducao qntProd : p.keySet()){

				result += p.get(qntProd);
					
			}
		}
		
		return result;
	}
	
	/**
	 * Retorna o número de sub tipo de produções
	 * 
	 * @return
	 */
	private Map<Long, Long> getMapaSubtipoProducoes(){
		Map<Long,Long> qnt = new HashMap<Long,Long>();
		
		for (SubtipoProducao subTipo : mapaSubTipos.getSecond()){
			qnt.put(subTipo.getId(), 0L);
		}
		
		return qnt;
	}
	
}
