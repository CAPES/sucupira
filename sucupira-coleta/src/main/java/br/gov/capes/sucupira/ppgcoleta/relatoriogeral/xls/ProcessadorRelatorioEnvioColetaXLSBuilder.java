package br.gov.capes.sucupira.ppgcoleta.relatoriogeral.xls;

import java.util.List;
import java.util.concurrent.Future;

import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.report.ParametrosRelatorio;
import br.gov.capes.arq.report.xls.AbstractXlsReportBuilder;
import br.gov.capes.arq.report.xls.XlsReportBuilder;
import br.gov.capes.arq.util.BeanUtil;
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
import br.gov.capes.sucupira.ppgcoleta.dominio.EntidadeRelatorio;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Processador responsável por gerar o relatório de envio do coleta em XLS
 * @author Jusabe Samuel
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorRelatorioEnvioColetaXLSBuilder extends ProcessadorSucupira{

	@Asynchronous
	public Future<SucupiraTempFile> gerarRelatorio(ParametrosRelatorio parametros, List<EntidadeRelatorio> entidades) throws Exception {
		
		XlsReportBuilder builder = new XlsReportBuilder();
		
		for(EntidadeRelatorio entidade : entidades){
			AbstractXlsReportBuilder<?> relatorioBuilder = instantiateXlsBuilder(entidade);
			relatorioBuilder.setParametros(parametros);
			builder.addReport(entidade.getLabel(), relatorioBuilder);
		}
		
		return new AsyncResult<SucupiraTempFile>(builder.finish());
	}

	private AbstractXlsReportBuilder<?> instantiateXlsBuilder(EntidadeRelatorio entidade) {

		if (entidade.getClasse().equals(Programa.class)) {
			return BeanUtil.getBean(ProgramaXlsBuilder.class);
		} else if (entidade.getClasse().equals(ConteudoMetadado.class)) {
			return BeanUtil.getBean(ConteudoMetadadoXlsBuilder.class);
		} else if (entidade.getClasse().equals(LinhaPesquisa.class)) {
			return BeanUtil.getBean(LinhaPesquisaXlsBuilder.class);
		} else if (entidade.getClasse().equals(ProjetoPesquisa.class)) {
			return BeanUtil.getBean(ProjetoPesquisaXlsBuilder.class);
		} else if (entidade.getClasse().equals(Disciplina.class)) {
			return BeanUtil.getBean(DisciplinaXlsBuilder.class);
		} else if (entidade.getClasse().equals(Turma.class)) {
			return BeanUtil.getBean(TurmaXlsBuilder.class);
		} else if (entidade.getClasse().equals(Docente.class)) {
			return BeanUtil.getBean(DocenteXlsBuilder.class);
		} else if (entidade.getClasse().equals(Discente.class)) {
			return BeanUtil.getBean(DiscenteXlsBuilder.class);
		} else if (entidade.getClasse().equals(ParticipanteProgramaIes.class)) {
			return BeanUtil.getBean(ParticipanteExternoXlsBuilder.class);
		} else if (entidade.getClasse().equals(Financiador.class)) {
			return BeanUtil.getBean(FinanciadorXlsBuilder.class);
		} else if (entidade.getClasse().equals(TrabalhoConclusao.class)) {
			return BeanUtil.getBean(TrabalhoConclusaoXlsBuilder.class);
		} else if (entidade.getClasse().equals(Producao.class)) {
			return BeanUtil.getBean(ProducaoXlsBuilder.class);
		} else if (entidade.getClasse().equals(ProducaoRelevante.class)) {
			return BeanUtil.getBean(ProducaoRelevanteXlsBuilder.class);
		} else if (entidade.getClasse().equals(PosDoc.class))
			return BeanUtil.getBean(PosDocXlsBuilder.class);
		else if (entidade.getClasse().equals(ProgramaMinterDinter.class)) {
            return BeanUtil.getBean(ProgramaMinterDinterXlsBuilder.class);
        } else if (entidade.getClasse().equals(Egresso.class)) {
            return BeanUtil.getBean(EgressoXlsBuilder.class);
        }
		
		return null;
	}

}
