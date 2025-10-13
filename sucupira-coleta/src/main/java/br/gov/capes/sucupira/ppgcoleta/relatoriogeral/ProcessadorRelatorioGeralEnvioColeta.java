package br.gov.capes.sucupira.ppgcoleta.relatoriogeral;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.report.pdf.SucupiraPdfReportIText;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.ConteudoMetadado;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.Egresso;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.PosDoc;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoRelevante;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.Turma;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dao.RelatorioGeralEnvioColetaDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.EntidadeRelatorio;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador que gera o relatorio geral do envio do coleta
 * 
 * @author Jusabe Samuel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioGeralEnvioColeta extends ProcessadorSucupira{

	@Inject
	RelatorioGeralEnvioColetaDao dao;
	
	@SuppressWarnings("deprecation")
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(ProgramaRelatorioDto programa, List<EntidadeRelatorio> entidades) throws IOException, DAOException, DocumentException{

		SucupiraPdfReportIText relatorioItext = new SucupiraPdfReportIText("Relatório de Dados Enviados do Coleta");
		
		DadosEnvioColetaDto dadosEnvioColetaDto = new DadosEnvioColetaDto(programa.dsCalendarioEnvio, programa.anoCalendario, programa.dataEnvio);
		
		if(EntidadeRelatorio.isContido(entidades, Programa.class)){

			relatorioItext.addSubRelatorio(programa);
			relatorioItext.addSubRelatorio(programa.listaCurso, "Curso(s)");
			
			List<InstituicaoEnsinoRelatorioDto> listaIes = dao.findIesByPrograma(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(listaIes, "Instituições de Ensino");
		}
		
		if(EntidadeRelatorio.isContido(entidades, ConteudoMetadado.class)){
			
			List<PropostaProgramaRelatorioDto> proposta = dao.findProposta(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(proposta, "Proposta", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, LinhaPesquisa.class)){
			
			List<LinhaPesquisaRelatorioDto> linhas = dao.findLinhasPesquisa(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(linhas, "Linhas de Pesquisa", dadosEnvioColetaDto);
		}

		if(EntidadeRelatorio.isContido(entidades, ProjetoPesquisa.class)){
			
			List<ProjetoPesquisaRelatorioDto> projetos = dao.findProjetosPesquisa(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(projetos, "Projetos de Pesquisa", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Disciplina.class)){
			
			List<DisciplinaRelatorioDto> disciplinas = dao.findDisciplinas(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(disciplinas, "Disciplinas", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Turma.class)){

			List<TurmaRelatorioDto> turmas = dao.findTurmas(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(turmas, "Turmas", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Docente.class)){


			List<DocenteRelatorioDto> docentes = dao.findDocentes(programa.idAddPrograma);
            if(ValidatorUtil.isNotEmpty(docentes)) {
                dao.preencherMinterDinterDTO(docentes);
            }

            relatorioItext.addSubRelatorio(docentes, "Docentes", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Discente.class)){

			List<DiscenteRelatorioDto> discentes = dao.findDiscentes(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(discentes, "Discentes", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, ParticipanteProgramaIes.class)){

			List<ParticipanteRelatorioDto> participantes = dao.findParticipantes(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(participantes, "Participantes Externos", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Financiador.class)){

			List<FinanciadorRelatorioDto> financiadores = dao.findFinanciadores(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(financiadores, "Financiadores", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, TrabalhoConclusao.class)){

			List<TrabalhoConclusaoRelatorioDto> trabalhos = dao.findTrabalhos(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(trabalhos, "Trabalhos de Conclusão", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, Producao.class)){
			List<ProducaoRelatorioDto> producoes = dao.findProducoes(programa.idAddPrograma, false);
			relatorioItext.addSubRelatorio(producoes, "Produções Intelectuais", dadosEnvioColetaDto);
		}
		
		if(EntidadeRelatorio.isContido(entidades, ProducaoRelevante.class)){
			List<ProducaoRelatorioDto> producoesRelevantes = dao.findProducoes(programa.idAddPrograma, true);
			relatorioItext.addSubRelatorio(producoesRelevantes, "Produções Mais Relevantes", dadosEnvioColetaDto);
		}

		if (EntidadeRelatorio.isContido(entidades, PosDoc.class)) {
			List<PosDocRelatorioDTO> posDocs = dao.findPosDocs(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(posDocs, "Pós-Doc", dadosEnvioColetaDto);
		}

        if (EntidadeRelatorio.isContido(entidades, Egresso.class)) {
            List<EgressoRelatorioDTO> egressos = dao.findEgressos(programa.idAddPrograma);
            relatorioItext.addSubRelatorio(egressos, "Egresso", dadosEnvioColetaDto);
        }

		if (EntidadeRelatorio.isContido(entidades, ProgramaMinterDinter.class)) {
			List<ProgramaMinterDinterRelatorioDTO> mintersDinters = dao.findMintersDinters(programa.idAddPrograma);
			relatorioItext.addSubRelatorio(mintersDinters, "Projeto de Cooperação entre Instituições", dadosEnvioColetaDto);
		}
		
		return new AsyncResult<SucupiraTempFile>(relatorioItext.finish());
	}



    /**
	 * Gera o relatório completo de dados enviados do coleta em formato pdf
	 * @param programa
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws DocumentException
	 */
	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(ProgramaRelatorioDto programa) throws IOException, DAOException, DocumentException{
		
		SucupiraPdfReportIText relatorioItext = new SucupiraPdfReportIText("Relatório de Dados Enviados do Coleta");
		
		DadosEnvioColetaDto dadosEnvioColetaDto = new DadosEnvioColetaDto(programa.dsCalendarioEnvio, programa.anoCalendario, programa.dataEnvio);
		
		relatorioItext.addSubRelatorio(programa);
		relatorioItext.addSubRelatorio(programa.listaCurso, "Curso(s)");
		
		List<InstituicaoEnsinoRelatorioDto> listaIes = dao.findIesByPrograma(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(listaIes, "Instituições de Ensino");
	
		List<PropostaProgramaRelatorioDto> proposta = dao.findProposta(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(proposta, "Proposta", dadosEnvioColetaDto);
	
		List<LinhaPesquisaRelatorioDto> linhas = dao.findLinhasPesquisa(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(linhas, "Linhas de Pesquisa", dadosEnvioColetaDto);

		List<ProjetoPesquisaRelatorioDto> projetos = dao.findProjetosPesquisa(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(projetos, "Projetos de Pesquisa", dadosEnvioColetaDto);
	
		List<DisciplinaRelatorioDto> disciplinas = dao.findDisciplinas(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(disciplinas, "Disciplinas", dadosEnvioColetaDto);

		List<TurmaRelatorioDto> turmas = dao.findTurmas(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(turmas, "Turmas", dadosEnvioColetaDto);
	
		List<DocenteRelatorioDto> docentes = dao.findDocentes(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(docentes, "Docentes", dadosEnvioColetaDto);
	
		List<DiscenteRelatorioDto> discentes = dao.findDiscentes(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(discentes, "Discentes", dadosEnvioColetaDto);
	
		List<ParticipanteRelatorioDto> participantes = dao.findParticipantes(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(participantes, "Participantes Externos", dadosEnvioColetaDto);
	
		List<FinanciadorRelatorioDto> financiadores = dao.findFinanciadores(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(financiadores, "Financiadores", dadosEnvioColetaDto);
	
		List<TrabalhoConclusaoRelatorioDto> trabalhos = dao.findTrabalhos(programa.idAddPrograma);
		relatorioItext.addSubRelatorio(trabalhos, "Trabalhos de Conclusão", dadosEnvioColetaDto);
	
		List<ProducaoRelatorioDto> producoes = dao.findProducoes(programa.idAddPrograma, false);
		relatorioItext.addSubRelatorio(producoes, "Produções Intelectuais", dadosEnvioColetaDto);
	
		List<ProducaoRelatorioDto> producoesRelevantes = dao.findProducoes(programa.idAddPrograma, true);
		relatorioItext.addSubRelatorio(producoesRelevantes, "Produções Mais Relevantes", dadosEnvioColetaDto);
		
		return new AsyncResult<SucupiraTempFile>(relatorioItext.finish());
	}
}
