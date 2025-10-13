package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Entidade responsável na criação do relatório de quantitativo de produções pelos Docentes
 * 
 * @author Taeko Elias
 *
 */
public class QuantitativoProdDocenteRelatorioBuilder extends AbstractComponentSucupiraReport {

	private List<PropostaDocente> conteudo;
	
	/** Rerpesenta as produções associadas aos Docentes */
	private Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param qntProducaoReal
	 */
	public QuantitativoProdDocenteRelatorioBuilder(List<PropostaDocente> conteudo, Map<Long, List<PropostaQuantProducaoDocente>> qntProducaoReal) {
		this.conteudo = conteudo;
		this.qntProducaoReal = qntProducaoReal;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addSubTopicoSecao("Produção do Docente: Quantitativos declarados (Geral) e consolidados com base nas produções declaradas na proposta (Recente)");
		for (PropostaDocente docente : conteudo){
			
			List<Object[]> dadosGerais = new ArrayList<Object[]>();
			dadosGerais.add(new Object[]{docente.getPessoa().getNome(),docente.getCategoria().getDenominacao()});
			addTabela(new String[]{"Nome","Categoria"}, dadosGerais, new int[]{0,30});
			
			int[] colunas = new int[23];
			colunas[0] = 10;
			
			addTabela(getIndices(),getDadosPreenchimento(docente),colunas);
		}
		
		addLegenda(getRodapeProducoes(), 3);
		addQuebraPagina();
	}
	
	private CabecalhoTabela[] getIndices(){
		CabecalhoTabela[] cabecalho = new CabecalhoTabela[4];
		cabecalho[0] = new CabecalhoTabela("Total Geral");
		cabecalho[0].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("Total Recente")});
		
		cabecalho[1] = new CabecalhoTabela("Bibliográfica",SucupiraITextStyle.coresIndiceTabelaAgrupada[0]);
		cabecalho[1].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("AP",SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("LIV",SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("TA",SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("OPB",SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("TPB",SucupiraITextStyle.coresIndiceTabelaAgrupada[0])});
		
		cabecalho[2] = new CabecalhoTabela("Técnica",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]);
		cabecalho[2].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("DMDI",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("DA",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("ED",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("DP",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("AT",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("ST",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("CCD",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("OE",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("PRT",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("DT",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("OPT",SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("TPT",SucupiraITextStyle.coresIndiceTabelaAgrupada[1])});
		
		cabecalho[3] = new CabecalhoTabela("Artística",SucupiraITextStyle.coresIndiceTabelaAgrupada[2]);
		cabecalho[3].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("AC",SucupiraITextStyle.coresIndiceTabelaAgrupada[2]),
				new CabecalhoTabela("AV",SucupiraITextStyle.coresIndiceTabelaAgrupada[2]),
				new CabecalhoTabela("MUS",SucupiraITextStyle.coresIndiceTabelaAgrupada[2]),
				new CabecalhoTabela("OPA",SucupiraITextStyle.coresIndiceTabelaAgrupada[2]),
				new CabecalhoTabela("TPA",SucupiraITextStyle.coresIndiceTabelaAgrupada[2])});
		
		return cabecalho;
	}
	
	private List<Object[]> getDadosPreenchimento(PropostaDocente docente) {
		
		List<Object[]> ds = new ArrayList<Object[]>();

		Map<Long,Long> qnt = getMapaSubtipoProducoes();
		Long total = 0L;
		if(ValidatorUtil.isNotEmpty(docente.getProducoesComplementares())){
			for (PropostaQuantProducaoDocente qntProd : docente.getProducoesComplementares()){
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
			Map<Long,Long> qntReal = getQntReal(docente.getId());
			ds.add(new Object[]{total,
					qnt.get(SubtipoProducao.ARTIGO_EM_PERIODICO),
					qnt.get(SubtipoProducao.LIVRO),
					qnt.get(SubtipoProducao.TRABALHO_EM_ANAIS),
					qnt.get(SubtipoProducao.OUTRO_BIBLIO),
					getTotalByTipo(docente.getProducoesComplementares(),TipoProducao.BIBLIOGRAFICA),
					qnt.get(SubtipoProducao.DESENVOLVIMENTO_MATERIAL_DIDATICO_INSTRUCIONAL),
					qnt.get(SubtipoProducao.DESENVOLVIMENTO_APLICATIVO),
					qnt.get(SubtipoProducao.EDITORIA),
					qnt.get(SubtipoProducao.DESENVOLVIMENTO_DE_PRODUTO),
					qnt.get(SubtipoProducao.APRESENTACAO_TRABALHO),
					qnt.get(SubtipoProducao.SERVICOS_TECNICOS),
					qnt.get(SubtipoProducao.CURSO_TEC_CURTA_DURACAO),
					qnt.get(SubtipoProducao.ORGANIZACAO_EVENTO),
					qnt.get(SubtipoProducao.PROGRAMA_RADIO_TV),
					qnt.get(SubtipoProducao.DESENVOLVIMENTO_TECNICA),
					qnt.get(SubtipoProducao.OUTRO_TEC),
					getTotalByTipo(docente.getProducoesComplementares(),TipoProducao.TECNICA),
					qnt.get(SubtipoProducao.ARTES_CENICAS),
					qnt.get(SubtipoProducao.ARTES_VISUAIS),
					qnt.get(SubtipoProducao.MUSICA),
					qnt.get(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL),
					getTotalByTipo(docente.getProducoesComplementares(),TipoProducao.ARTISTICA)});
			
			ds.add(new Object[]{getTotalQntReal(docente.getId()),
					qntReal.get(SubtipoProducao.ARTIGO_EM_PERIODICO),
					qntReal.get(SubtipoProducao.LIVRO),
					qntReal.get(SubtipoProducao.TRABALHO_EM_ANAIS),
					qntReal.get(SubtipoProducao.OUTRO_BIBLIO),
					getTotalByTipo(qntProducaoReal.get(docente.getId()), TipoProducao.BIBLIOGRAFICA),
					qntReal.get(SubtipoProducao.DESENVOLVIMENTO_MATERIAL_DIDATICO_INSTRUCIONAL),
					qntReal.get(SubtipoProducao.DESENVOLVIMENTO_APLICATIVO),
					qntReal.get(SubtipoProducao.EDITORIA),
					qntReal.get(SubtipoProducao.DESENVOLVIMENTO_DE_PRODUTO),
					qntReal.get(SubtipoProducao.APRESENTACAO_TRABALHO),
					qntReal.get(SubtipoProducao.SERVICOS_TECNICOS),
					qntReal.get(SubtipoProducao.CURSO_TEC_CURTA_DURACAO),
					qntReal.get(SubtipoProducao.ORGANIZACAO_EVENTO),
					qntReal.get(SubtipoProducao.PROGRAMA_RADIO_TV),
					qntReal.get(SubtipoProducao.DESENVOLVIMENTO_TECNICA),
					qntReal.get(SubtipoProducao.OUTRO_TEC),
					getTotalByTipo(qntProducaoReal.get(docente.getId()), TipoProducao.TECNICA),
					qntReal.get(SubtipoProducao.ARTES_CENICAS),
					qntReal.get(SubtipoProducao.ARTES_VISUAIS),
					qntReal.get(SubtipoProducao.MUSICA),
					qntReal.get(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL),
					getTotalByTipo(qntProducaoReal.get(docente.getId()), TipoProducao.ARTISTICA)});
		} else {
			ds.add(new Long[23]);
			ds.add(new Long[23]);
		}
		
		return ds;
	}

	/**
	 * Método responsável pela criação do rodapé de produções 
	 * 
	 * @return
	 */
	private String[] getRodapeProducoes(){
		return new String[]{"AP: Artigo em Periódico","LIV: Livros","TA: Trabalho em Anais",
				"OPB: Outras Produções Bibliograficos (Artigo em Jornais e Revistas, Tradução, Partitura, Outros)","TPB: Total de Produções Bibliograficas",
				"DMDI: Desenvolvimento de Material Didático e Instrucional","DA: Desenvolvimento de Aplicativo","ED: Editoria","DP: Desenvolvimento de Produto",
				"AT: Apresentação de Trabalho","ST: Serviço Técnico","CCD: Curso de Curta Duração","OE: Organização de Eventos","PRT: Programa de Rádio ou TV",
				"DT: Desenvolvimento de Técnica","OPT: Outras Produções Técnicas (Relatório de Pesquisa, Manutenção de Obra Artística,","Maquete, Cartas e Mapas)",
				"TPT: Total de Produções Técnicas","AC: Artes Cênicas","AV: Artes Visuais","MUS: Música","OPA: Outras Produções Artísticas","TPA: Total de Produções Artísticas"};
	}
	
	/**
	 * Retorna o número de produções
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
	 * Retorna o número total de produções tendo o tipo de produções passado como parâmetro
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
	 * Retorna o número de sub tipos de produção
	 * 
	 * @return
	 */
	private Map<Long, Long> getMapaSubtipoProducoes(){
		Map<Long,Long> qnt = new HashMap<Long,Long>();
		
		qnt.put(SubtipoProducao.ARTIGO_EM_PERIODICO,0L);
		qnt.put(SubtipoProducao.LIVRO,0L);
		qnt.put(SubtipoProducao.TRABALHO_EM_ANAIS,0L);
		qnt.put(SubtipoProducao.OUTRO_BIBLIO,0L);
		qnt.put(SubtipoProducao.DESENVOLVIMENTO_MATERIAL_DIDATICO_INSTRUCIONAL,0L);
		qnt.put(SubtipoProducao.DESENVOLVIMENTO_APLICATIVO,0L);
		qnt.put(SubtipoProducao.EDITORIA,0L);
		qnt.put(SubtipoProducao.DESENVOLVIMENTO_DE_PRODUTO,0L);
		qnt.put(SubtipoProducao.APRESENTACAO_TRABALHO,0L);
		qnt.put(SubtipoProducao.SERVICOS_TECNICOS,0L);
		qnt.put(SubtipoProducao.CURSO_TEC_CURTA_DURACAO,0L);
		qnt.put(SubtipoProducao.ORGANIZACAO_EVENTO,0L);
		qnt.put(SubtipoProducao.PROGRAMA_RADIO_TV,0L);
		qnt.put(SubtipoProducao.DESENVOLVIMENTO_TECNICA,0L);
		qnt.put(SubtipoProducao.OUTRO_TEC,0L);
		qnt.put(SubtipoProducao.ARTES_CENICAS,0L);
		qnt.put(SubtipoProducao.ARTES_VISUAIS,0L);
		qnt.put(SubtipoProducao.MUSICA,0L);
		qnt.put(SubtipoProducao.OUTRA_PRODUCAO_CULTURAL,0L);
		
		return qnt;
	}
	
}
