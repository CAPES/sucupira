package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.AbstractComponentSucupiraReport;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.pdf.SucupiraITextStyle;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;

/**
 * Entidade responsável pela criação de relatório de atuação referente ao Docente
 * 
 * @author Taeko Elias
 *
 */
public class AtuacaoDocenteRelatorioBuilder extends AbstractComponentSucupiraReport {

	public List<PropostaDocente> conteudo;
	private Map<Long,List<PropostaDocente>> outrasPropostas;
	private Map<Long,List<Docente>> outrasProgramas;
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param conteudo
	 * @param outrasPropostas
	 * @param outrasProgramas
	 */
	public AtuacaoDocenteRelatorioBuilder(List<PropostaDocente> conteudo, Map<Long,List<PropostaDocente>> outrasPropostas, Map<Long, List<Docente>> outrasProgramas) {
		
		this.conteudo = conteudo;
		this.outrasPropostas = outrasPropostas;
		this.outrasProgramas = outrasProgramas;
	}

	@Override
	public void montaEstruturaComponenteRelatorio(Document report)
			throws DAOException, DocumentException, FileNotFoundException {
		setDocument(report);
		
		addSubTopicoSecao("Corpo Docente - Atuação em Outra(s) Proposta(s) submetidas no Período ou em Programa(s) já existentes");
		int[] colunas = new int[13];
		colunas[0] = 15;
		colunas[1] = 10;
		addTabela(getIndices(), getDadosPreenchimento(), colunas);
		addLegenda(getRodapeAtuacao(), 1);
		
		addQuebraPagina();
	}
	
	private CabecalhoTabela[] getIndices(){
		
		CabecalhoTabela[] indices = new CabecalhoTabela[3];
		indices[0] = new CabecalhoTabela("Nome");
		indices[1] = new CabecalhoTabela("Categoria");
		indices[2] = new CabecalhoTabela("Situação em Outras Propostas e/ou Programas");
		
		indices[2].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("Outro(s) Programa(s) Proposto(s) no Período", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Programa(s) Ativo(s) no SNPG*", SucupiraITextStyle.coresIndiceTabelaAgrupada[1])});
		
		indices[2].getFilhos()[0].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("IES", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Nº/Ano", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Programa", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Categoria", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Dedicação (horas)", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("Área de Avaliação", SucupiraITextStyle.coresIndiceTabelaAgrupada[0])});
		
		indices[2].getFilhos()[0].getFilhos()[4].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("IES", SucupiraITextStyle.coresIndiceTabelaAgrupada[0]),
				new CabecalhoTabela("PPG", SucupiraITextStyle.coresIndiceTabelaAgrupada[0])});
		
		indices[2].getFilhos()[1].setFilhos(new CabecalhoTabela[]{new CabecalhoTabela("IES", SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("Programa", SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("Categoria", SucupiraITextStyle.coresIndiceTabelaAgrupada[1]),
				new CabecalhoTabela("Área de Avaliação", SucupiraITextStyle.coresIndiceTabelaAgrupada[1])});
		
		return indices;
	}

	private List<Object[]> getDadosPreenchimento() {
		List<Object[]> ds = new ArrayList<Object[]>();
		
		for (PropostaDocente docente : conteudo){
			
			String nome = docente.getPessoa().getNome();
			String categoria = docente.getCategoria().getDenominacao();
			
			List<Docente> outrosProg = outrasProgramas.get(docente.getPessoa().getId());
			List<PropostaDocente> outrasProp = outrasPropostas.get(docente.getPessoa().getId());
			
			int sizeProp = outrasProp != null ? outrasProp.size() : 0;
			int sizeProg = outrosProg != null ? outrosProg.size() : 0;
			
			if (sizeProp > sizeProg){
				
				int i = 0;
				if(outrasProp != null){
					for (PropostaDocente propDoc : outrasProp){
						
						String iesProposta = "-";
						String numAnoProposta = "-/-";
						String nomeProgProposta = "-";
						String categProposta = "-";
						String dedicacaoIesProposta = "-";
						String dedicacaoPPGProposta = "-";
						String areaAvalProposta = "-";
						
						
						iesProposta = propDoc.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino();
						numAnoProposta = propDoc.getPropostaPrograma().getNumeroAno();
						nomeProgProposta = propDoc.getPropostaPrograma().getDescricaoPrograma();
						categProposta = propDoc.getCategoria().getDenominacao().substring(0, 4)+".";
						
						dedicacaoIesProposta = (propDoc.getHorasDedicacaoIes() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoIes()) : dedicacaoIesProposta;
						dedicacaoPPGProposta = (propDoc.getHorasDedicacaoPrograma() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoPrograma()) : dedicacaoPPGProposta;
						
						if (ValidatorUtil.isNotEmpty(propDoc.getPropostaPrograma().getAreaAvaliacao()))
							areaAvalProposta = propDoc.getPropostaPrograma().getAreaAvaliacao().getNome();
						
						String iesPrograma = "-";
						String nomePrograma = "-";
						String categPrograma = "-";
						String areaAvalPrograma = "-";
						
						if (sizeProg>i){
							Docente d = outrosProg.get(i);
							iesPrograma = d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino();
							nomePrograma = d.getProgramaInstituicaoEnsino().getPrograma().getNome() + " ("+d.getProgramaInstituicaoEnsino().getPrograma().getCodigoSNPG()+") ";
							categPrograma = d.getCategoriaDocente().getDenominacao().substring(0, 4)+".";
							areaAvalPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
						}
						i++;
						
						ds.add(new Object[]{nome,categoria,iesProposta,numAnoProposta,nomeProgProposta,categProposta,dedicacaoIesProposta,dedicacaoPPGProposta,areaAvalProposta,
								iesPrograma,nomePrograma,categPrograma,areaAvalPrograma});
					}
				}
				
				
			} else if(sizeProg > 0) {
				int i = 0;
				
				if(outrosProg != null){
					for (Docente doc : outrosProg){
						
						String iesProposta = "-";
						String numAnoProposta = "-/-";
						String nomeProgProposta = "-";
						String categProposta = "-";
						String dedicacaoIesProposta = "-";
						String dedicacaoPPGProposta = "-";
						String areaAvalProposta = "-";
						
						if (sizeProp>i){
							PropostaDocente propDoc = outrasProp.get(i);
							
							iesProposta = propDoc.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino();
							numAnoProposta = propDoc.getPropostaPrograma().getNumeroAno();
							nomeProgProposta = propDoc.getPropostaPrograma().getDescricaoPrograma();
							categProposta = propDoc.getCategoria().getDenominacao().substring(0, 4)+".";
							
							dedicacaoIesProposta = (propDoc.getHorasDedicacaoIes() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoIes()) : dedicacaoIesProposta;
							dedicacaoPPGProposta = (propDoc.getHorasDedicacaoPrograma() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoPrograma()) : dedicacaoPPGProposta;
							
							if (ValidatorUtil.isNotEmpty(propDoc.getPropostaPrograma().getAreaAvaliacao()))
								areaAvalProposta = propDoc.getPropostaPrograma().getAreaAvaliacao().getNome();
						}
						
						String iesPrograma = "-";
						String nomePrograma = "-";
						String categPrograma = "-";
						String areaAvalPrograma = "-";
						
						iesPrograma = doc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino();
						nomePrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getNome() + " ("+doc.getProgramaInstituicaoEnsino().getPrograma().getCodigoSNPG()+") ";
						categPrograma = doc.getCategoriaDocente().getDenominacao().substring(0, 4)+".";
						areaAvalPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
						
						i++;
						
						ds.add(new Object[]{nome,categoria,iesProposta,numAnoProposta,nomeProgProposta,categProposta,dedicacaoIesProposta,dedicacaoPPGProposta,areaAvalProposta,
								iesPrograma,nomePrograma,categPrograma,areaAvalPrograma});
					}
				}
			}
			
		}
		
		return ds;
	}

	/**
	 * Método responsável pela criação do rodapé do relatório de atuação de Docente
	 * 
	 * @return
	 */
	private String[] getRodapeAtuacao(){
		return new String[]{" *Programa(s) que estejam na situação Em Funcionamento ou Em Projeto no Sistema Nacional de Pós-Graduação (SNPG) e no(s) qual(is) o(a) Docente consta ",
				"com atuação em curso na data de encerramento do Edital de Submissão de Proposta de Programa/Curso Novo."};
	}
	
}
