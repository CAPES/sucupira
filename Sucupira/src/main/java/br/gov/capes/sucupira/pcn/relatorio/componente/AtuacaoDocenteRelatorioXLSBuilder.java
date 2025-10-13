package br.gov.capes.sucupira.pcn.relatorio.componente;

import java.util.Calendar;
import java.util.List;
import java.util.Map;

import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.pdf.CabecalhoTabela;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;

/**
 * Entidade responsável pela criação do relatório de atuação de Docente em formato xls
 * 
 * @author Taeko Elias
 *
 */
public class AtuacaoDocenteRelatorioXLSBuilder extends AbstractXlsReportBuilder<PropostaDocente> {

	private List<PropostaDocente> conteudo;
	
	/** Representa outros tipos de proposta */
	private Map<Long,List<PropostaDocente>> outrasPropostas;
	
	private Map<Long,List<Docente>> outrasProgramas;
	
	/**
	 * Construtor padrão
	 * 
	 * @param conteudo
	 * @param outrasPropostas
	 * @param outrasProgramas
	 */
	public AtuacaoDocenteRelatorioXLSBuilder(List<PropostaDocente> conteudo, Map<Long,List<PropostaDocente>> outrasPropostas, Map<Long, List<Docente>> outrasProgramas) {
		this.conteudo = conteudo;
		this.outrasPropostas = outrasPropostas;
		this.outrasProgramas = outrasProgramas;
	}

	private CabecalhoTabela[] indicesTabela(){
		CabecalhoTabela[] indices = new CabecalhoTabela[3];
		
		indices[0] = new CabecalhoTabela("Nome");
		
		indices[1] = new CabecalhoTabela("Categoria");
		
		indices[2] = new CabecalhoTabela("Situação em Outras Propostas e/ou Programas",
				new CabecalhoTabela[]{
					new CabecalhoTabela("Outro(s) Programa(s) Proposto(s) no Período",
						new CabecalhoTabela[]{
							new CabecalhoTabela("IES"),
							new CabecalhoTabela("Proposta"),
							new CabecalhoTabela("Número/Ano Solicitação"),
							new CabecalhoTabela("Categoria"),
							new CabecalhoTabela("Dedicação (horas)",
									new CabecalhoTabela[]{
										new CabecalhoTabela("IES"),
										new CabecalhoTabela("PPG")
							} ),
							new CabecalhoTabela("Área de Avaliação")
					}),
					new CabecalhoTabela("Programa(s) Ativo(s) no SNPG*",
						new CabecalhoTabela[]{
							new CabecalhoTabela("IES"),
							new CabecalhoTabela("Programa"),
							new CabecalhoTabela("Código"),
							new CabecalhoTabela("Situação"),
							new CabecalhoTabela("Nível(eis)"),
							new CabecalhoTabela("Ano de Início"),
							new CabecalhoTabela("Nota"),
							new CabecalhoTabela("Categoria"),
							new CabecalhoTabela("Área de Avaliação")
						})
					});

		return indices;
	}
	
	@Override
	public void buildHeader() {
		addCustomHeader(indicesTabela());
		
	}

	@Override
	public void buildBody(ParametrosRelatorio parametros) {
		buildRows(conteudo);
		getRodapeAtuacao();
	}

	@Override
	public void buildRow(PropostaDocente obj) {
		String nome = obj.getPessoa().getNome();
		String categoria = obj.getCategoria().getDenominacao();
		
		List<Docente> outrosProg = outrasProgramas.get(obj.getPessoa().getId());
		List<PropostaDocente> outrasProp = outrasPropostas.get(obj.getPessoa().getId());
		
		int sizeProp = outrasProp != null ? outrasProp.size() : 0;
		int sizeProg = outrosProg != null ? outrosProg.size() : 0;
		
		if (sizeProp > sizeProg){
			
			int i = 0;
			if(outrasProp != null){
				for (PropostaDocente propDoc : outrasProp){
					
					String iesProposta = "-";
					String nomeProgProposta = "-";
					String numeroAnoProposta = "-/-";
					String categProposta = "-";
					String dedicacaoIesProposta = "-";
					String dedicacaoPPGProposta = "-";
					String areaAvalProposta = "-";
					
					
					iesProposta = propDoc.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino();
					nomeProgProposta = propDoc.getPropostaPrograma().getDescricaoPrograma();
					numeroAnoProposta = propDoc.getPropostaPrograma().getNumeroAno();
					categProposta = propDoc.getCategoria().getDenominacao().substring(0, 4)+".";
					
					dedicacaoIesProposta = (propDoc.getHorasDedicacaoIes() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoIes()) : dedicacaoIesProposta;
					dedicacaoPPGProposta = (propDoc.getHorasDedicacaoPrograma() != 0L) ? String.valueOf(propDoc.getHorasDedicacaoPrograma()) : dedicacaoPPGProposta;
					
					if (ValidatorUtil.isNotEmpty(propDoc.getPropostaPrograma().getAreaAvaliacao()))
						areaAvalProposta = propDoc.getPropostaPrograma().getAreaAvaliacao().getNome();
					
					String iesPrograma = "-";
					String nomePrograma = "-";
					String categPrograma = "-";
					String areaAvalPrograma = "-";
					String codigoPrograma = "-";
					String sitPrograma = "-";
					String nivelPrograma = "-";
					String anoInicioPrograma = "-";
					String notaPrograma = "-";
					
					if (sizeProg>i){
						Docente d = outrosProg.get(i);
						iesPrograma = d.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino();
						nomePrograma = d.getProgramaInstituicaoEnsino().getPrograma().getNome();
						codigoPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getCodigoSNPG();
						sitPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao();
						
						if (d.getProgramaInstituicaoEnsino().getPrograma().getCursos().size() > 1){
							nivelPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getGrauAcademico().getDenominacao()
									+"/"+d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getGrauAcademico().getDenominacao();
							
							Calendar cal = Calendar.getInstance();
							
							if (d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao() != null){
								cal.setTime(d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao());
								anoInicioPrograma = String.valueOf(cal.get(Calendar.YEAR));
							}
							
							if (d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getDataRecomendacao() != null){
								cal.setTime(d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getDataRecomendacao());
								anoInicioPrograma += "/"+String.valueOf(cal.get(Calendar.YEAR));
							}
							
						} else {
							nivelPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getGrauAcademico().getDenominacao();
							Calendar cal = Calendar.getInstance();
							
							if (d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao() != null){
								cal.setTime(d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao());
								anoInicioPrograma = String.valueOf(cal.get(Calendar.YEAR));
							}
						}
						
						notaPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getCsConceito();
						categPrograma = d.getCategoriaDocente().getDenominacao().substring(0, 4)+".";
						areaAvalPrograma = d.getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
						
					}
					i++;
					
					addRow(new Object[]{nome,categoria,iesProposta,nomeProgProposta,numeroAnoProposta,categProposta,dedicacaoIesProposta,dedicacaoPPGProposta,areaAvalProposta,
							iesPrograma,nomePrograma,codigoPrograma,sitPrograma,nivelPrograma,anoInicioPrograma,notaPrograma,categPrograma,areaAvalPrograma});
				}
			}
			
			
		} else if(sizeProg > 0) {
			int i = 0;
			
			if(outrosProg != null){
				for (Docente doc : outrosProg){
					
					String iesProposta = "-";
					String nomeProgProposta = "-";
					String numeroAnoProposta = "-/-";
					String categProposta = "-";
					String dedicacaoIesProposta = "-";
					String dedicacaoPPGProposta = "-";
					String areaAvalProposta = "-";
					
					if (sizeProp>i){
						PropostaDocente propDoc = outrasProp.get(i);
						
						iesProposta = propDoc.getPropostaPrograma().getIntituicaoEnsino().getInstituicao().getSgInstituicaoEnsino();
						nomeProgProposta = propDoc.getPropostaPrograma().getPrograma().getNome();
						numeroAnoProposta = propDoc.getPropostaPrograma().getNumeroAno();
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
					String codigoPrograma = "-";
					String sitPrograma = "-";
					String nivelPrograma = "-";
					String anoInicioPrograma = "-";
					String notaPrograma = "-";
					
					iesPrograma = doc.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getSgInstituicaoEnsino();
					nomePrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getNome();
					codigoPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getCodigoSNPG();
					sitPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getSituacaoPrograma().getTipoSituacao().getDenominacao();
					
					if (doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().size() > 1){
						nivelPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getGrauAcademico().getDenominacao()
								+"/"+doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getGrauAcademico().getDenominacao();
						
						Calendar cal = Calendar.getInstance();
						
						if (doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao() != null){
							cal.setTime(doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao());
							anoInicioPrograma = String.valueOf(cal.get(Calendar.YEAR));
						}
						
						if (doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getDataRecomendacao() != null){
							cal.setTime(doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(1).getDataRecomendacao());
							anoInicioPrograma += "/"+String.valueOf(cal.get(Calendar.YEAR));
						}
					} else {
						nivelPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getGrauAcademico().getDenominacao();
						Calendar cal = Calendar.getInstance();
						
						if (doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao() != null){
							cal.setTime(doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getDataRecomendacao());
							anoInicioPrograma = String.valueOf(cal.get(Calendar.YEAR));
						}
					}
					notaPrograma = String.valueOf(doc.getProgramaInstituicaoEnsino().getPrograma().getCursos().get(0).getCsConceito());
					categPrograma = doc.getCategoriaDocente().getDenominacao().substring(0, 4)+".";
					areaAvalPrograma = doc.getProgramaInstituicaoEnsino().getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome();
					
					i++;
					
					addRow(new Object[]{nome,categoria,iesProposta,nomeProgProposta,numeroAnoProposta,categProposta,dedicacaoIesProposta,dedicacaoPPGProposta,areaAvalProposta,
							iesPrograma,nomePrograma,codigoPrograma,sitPrograma,nivelPrograma,anoInicioPrograma,notaPrograma,categPrograma,areaAvalPrograma});
				}
			}
		} else {
			addRow(new Object[]{nome,categoria,"-","-","-","-","-","-","-",
					"-","-","-","-","-","-","-","-","-"});
		}
		
	}

	/**
	 * Método responsável pela criação do rodapé no relatório
	 * 
	 * @return
	 */
	private void getRodapeAtuacao(){
		addRow("");
		addRow(" *Programa(s) que estejam na situação Em Funcionamento, Em Projeto ou Em Desativação no Sistema Nacional de Pós-Graduação (SNPG) e no(s) qual(is) o(a) Docente consta com atuação em curso na data de encerramento do Edital de Submissão de Proposta de Programa/Curso Novo.");

	}
}
