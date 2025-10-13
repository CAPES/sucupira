package br.gov.capes.sucupira.gestaoppg.xls;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.helper.AreaConhecimentoHelper;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.jsf.DadosMigracaoProgramaHelper;
import br.gov.capes.sucupira.gestaoppg.util.XlsUtil;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;


@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioSintetizadoProgramaCurso extends ProcessadorSucupira {
	
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(Map<String, Object> params) throws Exception {	
		
		List<HashMap<String, Object>> programas = new ArrayList<>();
		List<String> conceitosSelecionados = (List<String>) params.get("conceitosSelecionados");
		List<AreaAvaliacao> areasAvaliacaoSelecionadas = (List<AreaAvaliacao>) params.get("areasAvaliacaoSelecionadas");
		
		programas = getDao(ProgramaDao.class).relatorioSintetizadoPrograma((long)(params.get("idIes")), 
				ParserUtil.parseString(params.get("nmPrograma")), 
				conceitosSelecionados, 
				ParserUtil.parseString(params.get("statusJuridico")),
				(long)(params.get("idRegiao")), 
				(long)(params.get("idUf")),
				(long)(params.get("idSituacao")), 
				(long)(params.get("idModalidade")),
				(long)(params.get("idNivel")), 
				areasAvaliacaoSelecionadas, 
				(long)(params.get("idConhecimento"))); 
		
		List<String[]> listaDeProgramas = preencherDadosProgramas(programas);
		
		List<String[]> listaDeCursos = preencherDadosCurso(programas);
		return new AsyncResult<SucupiraTempFile>(XlsUtil.gerarXLSFileSintetizado(listaDeProgramas, listaDeCursos));
	}


	private List<String[]> preencherDadosProgramas(List<HashMap<String, Object>> programas) {
		
		List<String[]> linhas = new ArrayList<String[]>();
		List<String[]> linhas2 = new ArrayList<String[]>();
		List<String> listaCdPrograma = new ArrayList<>();
		DadosMigracaoProgramaHelper helper = new DadosMigracaoProgramaHelper();
		
		linhas.add(new String[]{"Código Programa", "Programa", "Área Avaliação", "Grande Área", "Código Área Conhecimento","Área Conhecimento",
								"Colégio", "Sigla Modalidade", "Nome Modalidade", "Código Modalidade de Ensino", "Nome Modalidade de Ensino", "Regime Letivo", "Nível do PPG Histórico", "Nível do PPG Atual", "Nota do Programa",
								"Situação Programa", "Data de Início de Programa","Data de Desativação do Programa", "Programa em Rede?", "Programa Resultado de Migração?",
								"Código do Programa de Origem", "Programa de Origem", "Tipo da Migração", "Data da Migração",
								"E-mail do Programa", "Coordenador", "Email do Coordenador", "Telefone", "Código IES CAPES", "Código EMEC" ,"Sigla IES", "Nome IES",
								"Sigla IES Nacional", "Código IES Nacional","Natureza Jurídica",
								"an_igc", "nr_continuo_igc", "nr_faixa_igc", "nr_latitude", "nr_longitude", "CEP", "logradouro",
								"Bairro", "Município", "UF", "Região"});
		
		for(HashMap<String, Object> pr : programas){
			String grau = "";
			String temp = "";
			Programa p = new Programa(ParserUtil.parseLong(pr.get("idPrograma"))); 
			for (HashMap<String, Object> cr : programas) {
				
				Programa pr2 = new Programa(ParserUtil.parseLong(cr.get("idPrograma")));
				if(!cr.get("situacaoCurso").equals("DESATIVADO ") && !cr.get("situacaoCurso").equals("PERDA DE EFICÁCIA") && !cr.get("situacaoCurso").equals("SUSPENSÃO TEMPORÁRIA") && p.getId() == pr2.getId()) {
						temp = (String) cr.get("sgNivel");
						if (!grau.equals(""))
							grau = grau + "/" + temp;
						else
							grau = temp;
					}
			}
			if (!listaCdPrograma.contains((String) pr.get("cdPrograma"))) {
			
				List<MigracaoPrograma> migracoes = helper.getMigracaoOrigemByPrograma(p);
				
				boolean isDestinoMigracao = ValidatorUtil.isNotEmpty(migracoes);
				List<String> nmProgramasOrigem = new ArrayList<>();
				List<String> cdProgramasOrigem = new ArrayList<>();
				List<String> tiposMigracao = new ArrayList<>();
				List<String> datasMigracao = new ArrayList<>();
				
				for (MigracaoPrograma migracao : migracoes){
					nmProgramasOrigem.add(migracao.getProgramaOrigem().getNome());
					cdProgramasOrigem.add(migracao.getProgramaOrigem().getCodigo());
					tiposMigracao.add(migracao.getTipo().toString());
					datasMigracao.add(CalendarUtil.formatDate(migracao.getDataMigracao()));
				}
			
				
				linhas.add(new String[]{(String) pr.get("cdPrograma"),
										(String) pr.get("nmPrograma"),
										(String) pr.get("nmAvaliacao"), 
										AreaConhecimentoHelper.getGrandeArea(Long.valueOf(String.valueOf(pr.get("idAreaConhecimento")))).getNome() ,
										(String) pr.get("cdConhecimento"), 
										(String) pr.get("nmConhecimento"), 
										(String) pr.get("nmColegio"),
										((Character) pr.get("sgModalidade")).toString(),
										(String) pr.get("nmModalidade"),
										//(String) pr.get("codigoModalidadeEnsino").toString(),
										"0".equals(pr.get("codigoModalidadeEnsino").toString()) ? " " : (String) pr.get("codigoModalidadeEnsino").toString(),
										(String) pr.get("modalidadeEnsino"),
										(String) pr.get("regimeLetivo"),										
										"DO/ME".equals((String) pr.get("nivelPrograma")) ? "ME/DO" :(String) pr.get("nivelPrograma"),
										"DO/ME".equals(grau) ? "ME/DO" : grau,
										pr.get("notaPrograma") != null ? ((Character) pr.get("notaPrograma")).toString() : "-",
										(String) pr.get("situacaoPrograma"),
										pr.get("dtInicio") != null ? StringUtil.formataData((Date) pr.get("dtInicio")) : "-",
										pr.get("dtDesativacaoPrograma") != null ? StringUtil.formataData((Date) pr.get("dtDesativacaoPrograma")) : "-",
										(String) pr.get("emRede"),
										isDestinoMigracao ? "SIM" : "NÃO",
												isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(cdProgramasOrigem) : "",
										isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(nmProgramasOrigem) : "",
										isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(tiposMigracao) : "",
										isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(datasMigracao) : "",
										(String) pr.get("emailPpg"),
										pr.get("nmCoordenador") != null ? (String) pr.get("nmCoordenador") : "-",										
										(String) pr.get("email"),
										pr.get("telefone") != "" ? (String) pr.get("telefone") : "-",
										(String) pr.get("cdInstituicaoCapes"),
										(String) pr.get("cdEmec"),
										(String) pr.get("sgIes"),
										(String) pr.get("nmIes"),
										(String) pr.get("SgIesNacional"),
										(String) pr.get("cdIesNacional"),
										(String) pr.get("nmStatusJuridico"),
										pr.get("anIgc") != null ? ((BigDecimal) pr.get("anIgc")) + "" : "-",
										pr.get("nrContinuoIgc") != null ? ((BigDecimal) pr.get("nrContinuoIgc")) +"" : "-",
										pr.get("nrFaixaIgc") != null ? ((BigDecimal) pr.get("nrFaixaIgc")) +"" : "-",
										pr.get("nrLatitude") != null ? ((BigDecimal) pr.get("nrLatitude")) +"" : "-",
										pr.get("nrLongitude") != null ? ((BigDecimal) pr.get("nrLongitude")) +"" : "-",
										(String) pr.get("cep"),
										(String) pr.get("logradouro"),
										(String) pr.get("nmBairro"),
										(String) pr.get("nmMunicipio"),
										(String) pr.get("nmUf"),
										(String) pr.get("nmRegiao")	});
				listaCdPrograma.add((String) pr.get("cdPrograma"));

		        grau = "";
			}
		}
		
		return linhas;
	}
	private List<String[]> preencherDadosCurso(List<HashMap<String, Object>> programas) {

		List<String[]> linhas = new ArrayList<String[]>();
		HashMap<Long, Object> listaMigracoes = new HashMap<Long, Object>();
		DadosMigracaoProgramaHelper helper = new DadosMigracaoProgramaHelper();
		String grau = "";
		String temp = "";
		linhas.add(new String[]{"Código Programa", "Programa", "Área Avaliação", "Grande Área", "Código Área Conhecimento", "Área Conhecimento",
				"Colégio", "Sigla Modalidade", "Nome Modalidade","Código Modalidade de Ensino", "Nome Modalidade de Ensino", "Regime Letivo", "Nível do PPG Histórico", "Nível do PPG Atual", "Nota do Programa", "Situação Programa", "Código Curso", "Nome Curso", "Tipo Curso", "Data de Início de Programa", "Data Funcionamento",
		"Data Recomendação", "Data de Desativação do Programa", "Data de Desativação do Curso", "Situação Curso", "Nota Curso", "Sigla Nível Curso", "Nível Curso",
		"Programa em Rede", "Programa Resultado de Migração", "Código do Programa de Origem", "Programa de Origem", "Tipo da Migração", "Data da Migração", "E-mail do Programa",
		"Coordenador", "Email do Coordenador", "Telefone", "Código IES CAPES","Código EMEC",  "Sigla IES", "Nome IES", "Sigla IES Nacional", "Código IES Nacional", "Natureza Jurídica",
		"an_igc", "nr_continuo_igc", "nr_faixa_igc", "nr_latitude", "nr_longitude", "CEP", "logradouro", "Bairro", "Município", "UF",  "Região"});
	 
		for(HashMap<String, Object> pr : programas){

			Programa p = new Programa(ParserUtil.parseLong(pr.get("idPrograma")));
			
			for (HashMap<String, Object> cr : programas) {
				
				Programa pr2 = new Programa(ParserUtil.parseLong(cr.get("idPrograma")));
				if(!cr.get("situacaoCurso").equals("DESATIVADO ") && !cr.get("situacaoCurso").equals("PERDA DE EFICÁCIA") && !cr.get("situacaoCurso").equals("SUSPENSÃO TEMPORÁRIA") && p.getId() == pr2.getId()) {
						temp = (String) cr.get("sgNivel");
						if (!grau.equals(""))
							grau = grau + "/" + temp;
						else
							grau = temp;
					}
			}
			
			List<MigracaoPrograma> migracoes = new ArrayList<MigracaoPrograma>();
			List<String> nmProgramasOrigem = new ArrayList<>();
			List<String> cdProgramasOrigem = new ArrayList<>();
			List<String> tiposMigracao = new ArrayList<>();
			List<String> datasMigracao = new ArrayList<>();
			
			if (listaMigracoes.get(p.getId())==null) {
				migracoes = helper.getMigracaoOrigemByPrograma(p);
				listaMigracoes.put(p.getId(), migracoes);
			}else {
				migracoes = (List<MigracaoPrograma>) listaMigracoes.get(p.getId());
			}
			boolean isDestinoMigracao = ValidatorUtil.isNotEmpty(migracoes);
			
			for (MigracaoPrograma migracao : migracoes){
				nmProgramasOrigem.add(migracao.getProgramaOrigem().getNome());
				cdProgramasOrigem.add(migracao.getProgramaOrigem().getCodigo());
				tiposMigracao.add(migracao.getTipo().toString());
				datasMigracao.add(CalendarUtil.formatDate(migracao.getDataMigracao()));
			}
			linhas.add(new String[]{(String) pr.get("cdPrograma"),
					(String) pr.get("nmPrograma"),
					(String) pr.get("nmAvaliacao"),
					AreaConhecimentoHelper.getGrandeArea(Long.valueOf(String.valueOf(pr.get("idAreaConhecimento")))).getNome() ,
					(String) pr.get("cdConhecimento"),
					(String) pr.get("nmConhecimento"),
					(String) pr.get("nmColegio"),
					((Character) pr.get("sgModalidade")).toString(),
					(String) pr.get("nmModalidade"),
					//(String) pr.get("codigoModalidadeEnsino").toString(),
					"0".equals(pr.get("codigoModalidadeEnsino").toString()) ? " " : (String) pr.get("codigoModalidadeEnsino").toString(),
					(String) pr.get("modalidadeEnsino"),
					(String) pr.get("regimeLetivo"),
					"DO/ME".equals((String) pr.get("nivelPrograma")) ? "ME/DO" :(String) pr.get("nivelPrograma"),
					"DO/ME".equals(grau) ? "ME/DO" : grau,
					pr.get("notaPrograma") != null ? ((Character) pr.get("notaPrograma")).toString() : "-",
					(String) pr.get("situacaoPrograma"),
					(String) pr.get("cdCurso"),
					(String) pr.get("nmCurso"),
					(String) pr.get("tpCurso"),
					pr.get("dtInicio") != null ? StringUtil.formataData((Date) pr.get("dtInicio")) : "-",
					pr.get("dtFuncionamento") != null ? StringUtil.formataData((Date) pr.get("dtFuncionamento")) : "-",
					pr.get("dtRecomendacao") != null ? StringUtil.formataData((Date) pr.get("dtRecomendacao")) : "-",
					pr.get("dtDesativacaoPrograma") != null ? StringUtil.formataData((Date) pr.get("dtDesativacaoPrograma")) : "-",
					pr.get("dtDesativacao") != null ? StringUtil.formataData((Date) pr.get("dtDesativacao")) : "-",
					(String) pr.get("situacaoCurso"),
					pr.get("conceitoCurso") != null ? (String)pr.get("conceitoCurso") : "-",
					(String) pr.get("sgNivel"),
					(String) pr.get("nmNivel"),
					(String) pr.get("emRede"),
					isDestinoMigracao ? "SIM" : "NÃO",
					isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(cdProgramasOrigem) : "",
					isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(nmProgramasOrigem) : "",
					isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(tiposMigracao) : "",
					isDestinoMigracao ? StringUtil.geraStringUnicaSeparadaPorVirgula(datasMigracao) : "",
					(String) pr.get("emailPpg"),
					pr.get("nmCoordenador") != null ? (String) pr.get("nmCoordenador") : "-",
					(String) pr.get("email"),
					pr.get("telefone") != "" ? (String) pr.get("telefone") : "-",
					(String) pr.get("cdInstituicaoCapes"),
					(String) pr.get("cdEmec"),
					(String) pr.get("sgIes"),
					(String) pr.get("nmIes"),
					(String) pr.get("SgIesNacional"),
					(String) pr.get("cdIesNacional"),
					(String) pr.get("nmStatusJuridico"),
					pr.get("anIgc") != null ? ((BigDecimal) pr.get("anIgc")) + "" : "-",
					pr.get("nrContinuoIgc") != null ? ((BigDecimal) pr.get("nrContinuoIgc")) +"" : "-",
					pr.get("nrFaixaIgc") != null ? ((BigDecimal) pr.get("nrFaixaIgc")) +"" : "-",
					pr.get("nrLatitude") != null ? ((BigDecimal) pr.get("nrLatitude")) +"" : "-",
					pr.get("nrLongitude") != null ? ((BigDecimal) pr.get("nrLongitude")) +"" : "-",
					(String) pr.get("cep"),
					(String) pr.get("logradouro"),
					(String) pr.get("nmBairro"),
					(String) pr.get("nmMunicipio"),
					(String) pr.get("nmUf"),
					(String) pr.get("nmRegiao")	});
			  grau = "";
		}
		return linhas;
	}

}
